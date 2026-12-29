package com.progressone.nativeapp.data

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant
import java.time.ZoneOffset

class HealthConnectMapperTest {
    @Test fun mapsSleepSessionCorrectly() {
        val start = Instant.parse("2026-12-27T22:30:00Z")
        val end = Instant.parse("2026-12-28T06:45:00Z")
        val rec = HealthConnectMapper.mapSleep("sleep-1", start, end, ZoneOffset.UTC)
        assertNotNull(rec)
        assertEquals("sleep-1", rec!!.optString("hcId"))
        assertEquals("watch", rec.optString("source"))
        assertEquals("2026-12-28", rec.optString("date"))
        assertEquals("22:30", rec.optString("bed"))
        assertEquals("06:45", rec.optString("wake"))
        assertEquals(495, rec.optInt("minutes"))
    }

    @Test fun mapsWorkoutAndDeduplicatesByHcId() {
        val start = Instant.parse("2026-12-28T10:00:00Z")
        val end = Instant.parse("2026-12-28T10:50:00Z")
        val rec = HealthConnectMapper.mapWorkout(
            hcId = "ex-42",
            title = "Morning Run",
            startInstant = start,
            endInstant = end,
            zoneId = ZoneOffset.UTC,
            distanceKm = 8.42,
            activeKcal = 530.0,
            exerciseType = "Running",
        )
        assertNotNull(rec)
        assertEquals(50, rec!!.optInt("duration"))
        assertEquals("Morning Run", rec.optString("name"))
        assertEquals("watch", rec.optString("source"))
        assertEquals("10:00", rec.optString("startTime"))
        assertEquals(8.42, rec.optDouble("distanceKm"), 0.001)
        assertEquals(530.0, rec.optDouble("activeKcal"), 0.1)
        assertEquals("Running", rec.optString("exerciseType"))
        assertTrue(rec.optString("notes").contains("8.42 km"))
        assertTrue(HealthConnectMapper.alreadyImported(listOf(rec), "ex-42"))
        assertFalse(HealthConnectMapper.alreadyImported(listOf(rec), "ex-99"))
    }

    @Test fun rejectsInvalidDuration() {
        val t = Instant.parse("2026-12-28T10:00:00Z")
        assertNull(HealthConnectMapper.mapSleep("s1", t, t.plusSeconds(60), ZoneOffset.UTC))
        assertNull(HealthConnectMapper.mapWorkout("w1", "Bad", t, t, ZoneOffset.UTC))
    }

    @Test fun mapsBiometricAndRejectsInvalidValues() {
        val rhr = HealthConnectMapper.mapBiometric("bio-1", "2026-12-28", "rhr", 54.6, "bpm")
        assertNotNull(rhr)
        assertEquals("rhr", rhr!!.optString("kind"))
        assertEquals(54.6, rhr.optDouble("value"), 0.01)
        assertEquals("watch", rhr.optString("source"))

        assertNull(HealthConnectMapper.mapBiometric("bio-2", "2026-12-28", "unknown_kind", 60.0, "bpm"))
        assertNull(HealthConnectMapper.mapBiometric("bio-3", "2026-12-28", "hrv", 0.0, "ms"))
        assertNull(HealthConnectMapper.mapBiometric("bio-4", "2026-12-28", "hrv", Double.NaN, "ms"))
    }

    @Test fun deduplicatesOverlappingSleepAcrossWatchAndManual() {
        val manualSleep = JSONObject()
            .put("id", "manual-sleep-1")
            .put("date", "2026-12-28")
            .put("bed", "23:00")
            .put("wake", "07:00")
            .put("minutes", 480)
        val watchStart = Instant.parse("2026-12-27T23:20:00Z")
        val watchEnd = Instant.parse("2026-12-28T06:50:00Z")
        assertTrue(
            HealthConnectMapper.hasOverlappingEntry(
                existing = listOf(manualSleep),
                hcId = "hc-new-sleep",
                date = "2026-12-28",
                startInstant = watchStart,
                endInstant = watchEnd,
                zoneId = ZoneOffset.UTC,
                isSleep = true,
            )
        )
        assertFalse(
            HealthConnectMapper.hasOverlappingEntry(
                existing = listOf(manualSleep),
                hcId = "hc-other-day",
                date = "2026-12-27",
                startInstant = watchStart.minusSeconds(86400),
                endInstant = watchEnd.minusSeconds(86400),
                zoneId = ZoneOffset.UTC,
                isSleep = true,
            )
        )
    }

    @Test fun deduplicatesOverlappingWorkoutsButAllowsSeparateSessions() {
        val manualWorkout = JSONObject()
            .put("id", "manual-gym-1")
            .put("date", "2026-12-28")
            .put("startTime", "18:00")
            .put("duration", 60)

        // Watch workout at 18:15-19:00 overlaps manual 18:00-19:00
        assertTrue(
            HealthConnectMapper.hasOverlappingEntry(
                existing = listOf(manualWorkout),
                hcId = "hc-overlap",
                date = "2026-12-28",
                startInstant = Instant.parse("2026-12-28T18:15:00Z"),
                endInstant = Instant.parse("2026-12-28T19:00:00Z"),
                zoneId = ZoneOffset.UTC,
                isSleep = false,
            )
        )
        // Morning run at 07:00-07:45 does NOT overlap evening workout
        assertFalse(
            HealthConnectMapper.hasOverlappingEntry(
                existing = listOf(manualWorkout),
                hcId = "hc-morning",
                date = "2026-12-28",
                startInstant = Instant.parse("2026-12-28T07:00:00Z"),
                endInstant = Instant.parse("2026-12-28T07:45:00Z"),
                zoneId = ZoneOffset.UTC,
                isSleep = false,
            )
        )
    }

    @Test fun adjustsRecoveryScoreWithinBounds() {
        assertEquals(0, HealthConnectMapper.adjustRecoveryScore(0, 50.0, 80.0))
        // Low RHR (+4) and high HRV (+6) = +10
        assertEquals(80, HealthConnectMapper.adjustRecoveryScore(70, 52.0, 75.0))
        // High RHR (-6) and low HRV (-6) = -12
        assertEquals(48, HealthConnectMapper.adjustRecoveryScore(60, 80.0, 25.0))
        // Clamped to 0..100
        assertEquals(100, HealthConnectMapper.adjustRecoveryScore(95, 48.0, 90.0))
        assertEquals(0, HealthConnectMapper.adjustRecoveryScore(8, 82.0, 20.0))
    }

    @Test fun exposesAllEightWatchDataTypes() {
        assertEquals(8, HealthDataType.entries.size)
        assertEquals(8, HealthConnectSync.ALL_PERMISSIONS.size)
        assertEquals(3_600_000L, HealthConnectSync.SYNC_INTERVAL_MS)
    }
}

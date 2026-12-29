package com.progressone.nativeapp.data

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant
import java.time.ZoneOffset

class GadgetbridgeMapperTest {
    @Test fun normalizesSecondsAndMilliseconds() {
        assertEquals(1_766_900_000L, GadgetbridgeMapper.normalizeEpochSeconds(1_766_900_000L))
        assertEquals(1_766_900_000L, GadgetbridgeMapper.normalizeEpochSeconds(1_766_900_000_000L))
        assertEquals(0L, GadgetbridgeMapper.normalizeEpochSeconds(-1L))
    }

    @Test fun parsesFlatAndNestedSummaryDataSafely() {
        val flat = GadgetbridgeMapper.parseSummaryMetrics("""{"calories":412,"distance":6250,"steps":7800,"avgHr":148}""")
        assertEquals(412.0, flat.calories!!, 0.01)
        assertEquals(6250.0, flat.distanceMeters!!, 0.01)
        assertEquals(7800L, flat.steps)
        assertEquals(148.0, flat.avgHr!!, 0.01)

        val nested = GadgetbridgeMapper.parseSummaryMetrics("""{"activeCalories":{"value":290},"distanceMeters":{"value":3100}}""")
        assertEquals(290.0, nested.calories!!, 0.01)
        assertEquals(3100.0, nested.distanceMeters!!, 0.01)

        val broken = GadgetbridgeMapper.parseSummaryMetrics("{not-json")
        assertNull(broken.calories)
        assertNull(broken.distanceMeters)
    }

    @Test fun extractsSleepSessionsBridgingBriefGapsForHuamiAndStandard() {
        val base = Instant.parse("2026-12-27T23:00:00Z").epochSecond
        val samples = mutableListOf<GbRawSample>()
        // 180 minutes of Huami sleep with a 10-minute awake gap in the middle
        for (m in 0 until 180) {
            if (m in 90..99) continue
            val kind = when {
                m in 20..70 -> 123 // DEEP
                m in 120..145 -> 125 // REM
                else -> 121 // LIGHT
            }
            samples += GbRawSample(base + m * 60L, 0, 56, kind)
        }
        val sessions = GadgetbridgeMapper.extractSleepSessions(samples, huamiStyle = true, ZoneOffset.UTC)
        assertEquals(1, sessions.size)
        assertEquals(180, ((sessions.first().endInstant.epochSecond - sessions.first().startInstant.epochSecond) / 60L).toInt())
        assertTrue(sessions.first().deepMinutes > 0)
        assertTrue(sessions.first().remMinutes > 0)

        // Standard ActivityKind sleep (2=light, 4=deep)
        val stdSamples = (0 until 120).map { m -> GbRawSample(base + m * 60L, 0, 58, if (m < 40) 4 else 2) }
        val stdSessions = GadgetbridgeMapper.extractSleepSessions(stdSamples, huamiStyle = false, ZoneOffset.UTC)
        assertEquals(1, stdSessions.size)
    }

    @Test fun computesDailyStepsAndFiltersInvalidRestingHr() {
        val base = Instant.parse("2026-12-28T01:00:00Z").epochSecond
        val samples = listOf(
            GbRawSample(base, 0, 0, 121),
            GbRawSample(base + 60, 0, 255, 121),
            GbRawSample(base + 120, 0, 52, 121),
            GbRawSample(base + 180, 0, 54, 121),
            GbRawSample(base + 240, 0, 55, 123),
            GbRawSample(base + 300, 0, 56, 123),
            GbRawSample(base + 360, 0, 58, 121),
            GbRawSample(base + 36000, 1200, 95, 16),
            GbRawSample(base + 36600, 2300, 102, 16),
        )
        val map = GadgetbridgeMapper.computeDailyStepsAndRhr(samples, huamiStyle = true, ZoneOffset.UTC)
        val day = map["2026-12-28"]
        assertNotNull(day)
        assertEquals(3500L, day!!.steps)
        assertEquals(54.0, day.restingHrBpm!!, 0.01)
    }

    @Test fun mapsGadgetbridgeRecordsAndDeduplicatesAgainstHealthConnect() {
        val workout = GadgetbridgeMapper.mapWorkout(
            GbRawWorkout(
                id = 7,
                name = "",
                startEpochSec = Instant.parse("2026-12-28T18:00:00Z").epochSecond,
                endEpochSec = Instant.parse("2026-12-28T18:45:00Z").epochSecond,
                activityKind = 32,
                summaryJson = """{"calories":420,"distance":7500}""",
                deviceName = "Amazfit Bip 5",
            ),
            ZoneOffset.UTC,
        )
        assertNotNull(workout)
        assertEquals("gadgetbridge", workout!!.optString("source"))
        assertEquals("Running", workout.optString("name"))
        assertEquals("Amazfit Bip 5", workout.optString("watchDevice"))
        assertTrue(HealthConnectSync.isWatchEntry(workout))
        assertEquals("Gadgetbridge · Amazfit Bip 5", HealthConnectSync.watchSourceLabel(workout))
        assertEquals(7.5, workout.optDouble("distanceKm"), 0.01)
        assertEquals(3_600_000L, GadgetbridgeImporter.SYNC_INTERVAL_MS)

        val manualSameWindow = JSONObject()
            .put("id", "manual_1")
            .put("date", "2026-12-28")
            .put("startTime", "18:10")
            .put("duration", 40)
        assertTrue(
            HealthConnectMapper.hasOverlappingEntry(
                existing = listOf(manualSameWindow),
                hcId = workout.optString("hcId"),
                date = "2026-12-28",
                startInstant = Instant.parse("2026-12-28T18:00:00Z"),
                endInstant = Instant.parse("2026-12-28T18:45:00Z"),
                zoneId = ZoneOffset.UTC,
                isSleep = false,
            )
        )
    }
}

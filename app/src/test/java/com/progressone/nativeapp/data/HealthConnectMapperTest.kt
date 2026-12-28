package com.progressone.nativeapp.data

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
        assertEquals("2026-12-28", rec.optString("date"))
        assertEquals("22:30", rec.optString("bed"))
        assertEquals("06:45", rec.optString("wake"))
        assertEquals(495, rec.optInt("minutes"))
    }

    @Test fun mapsWorkoutAndDeduplicatesByHcId() {
        val start = Instant.parse("2026-12-28T10:00:00Z")
        val end = Instant.parse("2026-12-28T10:50:00Z")
        val rec = HealthConnectMapper.mapWorkout("ex-42", "Morning Run", start, end, ZoneOffset.UTC)
        assertNotNull(rec)
        assertEquals(50, rec!!.optInt("duration"))
        assertEquals("Morning Run", rec.optString("name"))
        assertTrue(HealthConnectMapper.alreadyImported(listOf(rec), "ex-42"))
        assertFalse(HealthConnectMapper.alreadyImported(listOf(rec), "ex-99"))
    }

    @Test fun rejectsInvalidDuration() {
        val t = Instant.parse("2026-12-28T10:00:00Z")
        assertNull(HealthConnectMapper.mapSleep("s1", t, t.plusSeconds(60), ZoneOffset.UTC))
        assertNull(HealthConnectMapper.mapWorkout("w1", "Bad", t, t, ZoneOffset.UTC))
    }
}

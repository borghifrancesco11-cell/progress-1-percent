package com.progressone.nativeapp.data

import org.junit.Assert.*
import org.junit.Test

class GymWorkoutOcrTest {
    @Test fun parsesTreadmillDisplayHmsKmKcal() {
        val parsed = GymWorkoutOcr.parse("TIME 0:42:35\nDIST 6.45 km\nCAL 512 kcal")
        assertEquals(43, parsed.durationMinutes)
        assertEquals(6.45, parsed.distanceKm!!, 0.01)
        assertEquals(512, parsed.caloriesKcal)
        assertTrue(parsed.hasAny)
        assertTrue(parsed.summaryNote.contains("43 min"))
    }

    @Test fun parsesEuropeanCommaAndMinutes() {
        val parsed = GymWorkoutOcr.parse("35 min  4,2 km  310 cal")
        assertEquals(35, parsed.durationMinutes)
        assertEquals(4.2, parsed.distanceKm!!, 0.01)
        assertEquals(310, parsed.caloriesKcal)
    }

    @Test fun convertsMilesToKm() {
        val parsed = GymWorkoutOcr.parse("28:10 3.0 mi 290 kcal")
        assertEquals(28, parsed.durationMinutes)
        assertEquals(4.83, parsed.distanceKm!!, 0.05)
        assertEquals(290, parsed.caloriesKcal)
    }

    @Test fun returnsEmptyMetricsForNoise() {
        val parsed = GymWorkoutOcr.parse("TECHNOGYM EXCITE")
        assertFalse(parsed.hasAny)
        assertEquals("", parsed.summaryNote)
    }
}

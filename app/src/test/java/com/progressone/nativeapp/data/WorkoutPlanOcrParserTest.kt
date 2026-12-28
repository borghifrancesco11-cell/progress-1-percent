package com.progressone.nativeapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutPlanOcrParserTest {
    @Test
    fun parsesItalianPrintedSheetWithRestAndMaxReps() {
        val raw = """
            Scheda palestra - Marzo 2025

            Giorno 1 - Spinta
            Panca piana bilanciere 4x8-10 rec 90s
            Spinte manubri in salita 3x12 (60s)
            Dip alle parallele 3x max rec 60s

            Giorno 2 - Trazione
            Trazioni presa larga 4x6-8 rec 120s
            Rematore con bilanciere 3x10 rec 90s
            Curl bicipiti con manubri 3x12 (45s)
        """.trimIndent()

        val plan = WorkoutPlanOcrParser.parse(raw, defaultName = "Scheda Marzo", todayIso = "2026-12-28")
        assertNotNull(plan)
        assertEquals("ocr", plan!!.source)
        assertEquals(2, plan.days.size)
        assertEquals("Giorno 1 - Spinta", plan.days[0].title)
        assertEquals(3, plan.days[0].exercises.size)
        assertEquals("Panca piana bilanciere", plan.days[0].exercises[0].name)
        assertEquals(4, plan.days[0].exercises[0].sets)
        assertEquals("8-10", plan.days[0].exercises[0].reps)
        assertEquals(90, plan.days[0].exercises[0].restSec)
        assertEquals("max", plan.days[0].exercises[2].reps.lowercase())
        assertEquals(60, plan.days[0].exercises[2].restSec)
        assertEquals("Giorno 2 - Trazione", plan.days[1].title)
        assertEquals(120, plan.days[1].exercises[0].restSec)
    }

    @Test
    fun parsesEnglishPrintedSheetWithSpacesAndParens() {
        val raw = """
            Gym Workout Sheet - March 2025

            Day 1 - Push
            Barbell bench press 4x8-10 rest 90s
            Incline dumbbell press 3 x 12 (60s)
            Tricep cable pushdown 3x15 (45s)

            Day 2 - Pull
            Wide grip pull-ups 4x6-8 rest 120s
            Barbell bent-over row 3x10 rest 90s
            Dumbbell hammer curl 3x12 (45s)
        """.trimIndent()

        val plan = WorkoutPlanOcrParser.parse(raw, todayIso = "2026-12-28")
        assertNotNull(plan)
        assertEquals(2, plan!!.days.size)
        assertEquals(3, plan.days[0].exercises.size)
        assertEquals("12", plan.days[0].exercises[1].reps)
        assertEquals(60, plan.days[0].exercises[1].restSec)
        assertEquals("45".toInt(), plan.days[1].exercises[2].restSec)
    }

    @Test
    fun fallsBackToSingleDayAndRejectsNoise() {
        val singleDay = WorkoutPlanOcrParser.parse("Squat 5x5 rec 2min\nBench Press 3x8")
        assertNotNull(singleDay)
        assertEquals(1, singleDay!!.days.size)
        assertEquals("Day 1", singleDay.days[0].title)
        assertEquals(2, singleDay.days[0].exercises.size)
        assertEquals(120, singleDay.days[0].exercises[0].restSec)

        assertNull(WorkoutPlanOcrParser.parse("   \n\n"))
        assertNull(WorkoutPlanOcrParser.parse("Gym Membership Receipt\nTotal EUR 45.00"))
    }
}

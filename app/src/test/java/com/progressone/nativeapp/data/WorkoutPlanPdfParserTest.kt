package com.progressone.nativeapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutPlanPdfParserTest {
    @Test fun parsesMultiDayItalianPdfWithTwoLineRowsAndRestNotations() {
        val raw = """
            Giorno 1 - Spinta
            Esercizio / Serie / Rip / Rec
            Panca Piana
            4x8 rec 1'30"
            Military Press 3x10 90"
            Dips 3x12 rec 2 min

            Giorno 2 - Tirata
            Trazioni 4x6 120s
            Rematore Bilanciere
            4x10 rec 90"
        """.trimIndent()

        val plan = WorkoutPlanOcrParser.parse(raw, defaultName = "Scheda Inverno", source = "pdf")
        assertNotNull(plan)
        assertEquals("pdf", plan!!.source)
        assertEquals("Scheda Inverno", plan.name)
        assertEquals(2, plan.days.size)

        val day1 = plan.days[0]
        assertEquals(3, day1.exercises.size)
        assertEquals("Panca Piana", day1.exercises[0].name)
        assertEquals(4, day1.exercises[0].sets)
        assertEquals("8", day1.exercises[0].reps)
        assertEquals(90, day1.exercises[0].restSec)
        assertEquals(90, day1.exercises[1].restSec)
        assertEquals(120, day1.exercises[2].restSec)

        val day2 = plan.days[1]
        assertEquals(2, day2.exercises.size)
        assertEquals("Trazioni", day2.exercises[0].name)
        assertEquals("Rematore Bilanciere", day2.exercises[1].name)
        assertEquals(90, day2.exercises[1].restSec)

        val tpl = WorkoutPlanValidator.dayToGymTemplate(plan.name, day1, stableId = "plan_test_d0")
        assertEquals("plan_test_d0", tpl.optString("id"))
        assertTrue(tpl.optJSONArray("exercises")!!.length() == 3)
    }

    @Test fun validatesPdfSourceRoundTrip() {
        val plan = WorkoutPlan(
            id = "pdf_roundtrip_1",
            name = "My PDF Plan",
            source = "pdf",
            days = listOf(
                WorkoutPlanDay(
                    title = "Upper",
                    exercises = listOf(WorkoutPlanExercise("Bench Press", 4, "8-10", 90)),
                )
            ),
        )
        val restored = WorkoutPlanValidator.fromJson(WorkoutPlanValidator.toJson(plan))
        assertNotNull(restored)
        assertEquals("pdf", restored!!.source)
        assertEquals("My PDF Plan", restored.name)
    }
}

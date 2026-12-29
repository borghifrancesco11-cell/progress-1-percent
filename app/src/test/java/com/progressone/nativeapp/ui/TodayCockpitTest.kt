package com.progressone.nativeapp.ui

import com.progressone.nativeapp.ui.today.buildBodyPulseModel
import com.progressone.nativeapp.ui.today.buildNextActions
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayCockpitTest {
    private fun emptySnapshot(
        foods: List<JSONObject> = emptyList(),
        gymWorkouts: List<JSONObject> = emptyList(),
        sleeps: List<JSONObject> = emptyList(),
        biometrics: List<JSONObject> = emptyList(),
        tasks: List<JSONObject> = emptyList(),
        exams: List<JSONObject> = emptyList(),
        transactions: List<JSONObject> = emptyList(),
        monthBudget: Double = 0.0
    ): AppSnapshot = AppSnapshot(
        trackers = emptyList(),
        tasks = tasks,
        challenges = emptyList(),
        garments = emptyList(),
        outfits = emptyList(),
        wears = emptyList(),
        subjects = emptyList(),
        grades = emptyList(),
        exams = exams,
        transactions = transactions,
        packing = emptyList(),
        wishlist = emptyList(),
        foods = foods,
        sleeps = sleeps,
        gymTemplates = emptyList(),
        gymWorkouts = gymWorkouts,
        logs = emptyList(),
        goalGrade = 7.0,
        monthBudget = monthBudget,
        biometrics = biometrics
    )

    @Test
    fun bodyPulseAdaptsToEnabledModulesAndWatchSync() {
        val none = buildBodyPulseModel(emptySnapshot(), setOf("track", "knowledge"), "2026-12-29")
        assertFalse(none.isVisible)

        val snap = emptySnapshot(
            foods = listOf(JSONObject().put("id", "f1").put("date", "2026-12-29").put("kcal", 1680.0)),
            gymWorkouts = listOf(JSONObject().put("id", "w1").put("date", "2026-12-29").put("name", "Upper Strength").put("duration", 48)),
            sleeps = listOf(JSONObject().put("id", "s1").put("date", "2026-12-29").put("bed", "23:15").put("wake", "07:00").put("minutes", 465).put("quality", 4).put("source", "health_connect"))
        )
        val full = buildBodyPulseModel(snap, setOf("food", "gym", "sleep"), "2026-12-29", foodTargetKcal = 2200.0)
        assertTrue(full.isVisible)
        assertTrue(full.showNutrition && full.showTraining && full.showRecovery)
        assertEquals(1680, full.todayKcal)
        assertTrue(full.trainedToday)
        assertEquals(48, full.workoutMinutes)
        assertEquals(465, full.sleepMinutes)
        assertTrue(full.watchSynced)

        val foodOnly = buildBodyPulseModel(snap, setOf("food"), "2026-12-29")
        assertTrue(foodOnly.showNutrition)
        assertFalse(foodOnly.showTraining)
        assertFalse(foodOnly.showRecovery)
        assertNull(buildBodyPulseModel(emptySnapshot(), setOf("sleep"), "2026-12-29").sleepScore)
    }

    @Test
    fun urgentOnlyActionsSuppressesRoutineNudgesAndCapsAtTwo() {
        val calm = emptySnapshot()
        assertTrue(
            buildNextActions(calm, setOf("track", "tasks", "food", "gym", "sleep"), "2026-12-29", maxItems = 2, urgentOnly = true).isEmpty()
        )

        val urgent = emptySnapshot(
            tasks = listOf(JSONObject().put("id", "t1").put("name", "Tax").put("due", "2026-12-20").put("done", false)),
            exams = listOf(JSONObject().put("id", "e1").put("title", "Math").put("date", "2026-12-30")),
            transactions = listOf(JSONObject().put("id", "m1").put("type", "expense").put("amount", 900.0).put("date", "2026-12-29")),
            monthBudget = 500.0
        )
        val picked = buildNextActions(urgent, setOf("tasks", "school", "money"), "2026-12-29", maxItems = 2, urgentOnly = true)
        assertEquals(2, picked.size)
        assertEquals(AppRoute.Life(LifeTab.TASKS), picked[0].route)
        assertEquals(AppRoute.Mind(MindTab.SCHOOL), picked[1].route)
    }
}

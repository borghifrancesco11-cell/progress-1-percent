package com.progressone.nativeapp.data

import com.progressone.nativeapp.ai.AiContextBuilder
import com.progressone.nativeapp.ui.AppSnapshot
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LookmaxEngineTest {
    private fun snapshot(
        items: List<JSONObject> = LookmaxDefaults.defaultItems("2026-12-28"),
        logs: List<LocalStore.Entry> = emptyList(),
        sleeps: List<JSONObject> = emptyList(),
        workouts: List<JSONObject> = emptyList(),
    ): AppSnapshot = AppSnapshot(
        trackers = emptyList(),
        tasks = emptyList(),
        challenges = emptyList(),
        garments = emptyList(),
        outfits = emptyList(),
        wears = emptyList(),
        subjects = emptyList(),
        grades = emptyList(),
        exams = emptyList(),
        transactions = emptyList(),
        packing = emptyList(),
        wishlist = emptyList(),
        foods = emptyList(),
        sleeps = sleeps,
        gymTemplates = emptyList(),
        gymWorkouts = workouts,
        logs = logs,
        goalGrade = 7.0,
        monthBudget = 0.0,
        lookmaxItems = items,
    )

    @Test
    fun zeroCompletionsReturnsNullScoreWithoutPenalty() {
        val snap = snapshot()
        val summary = LookmaxEngine.summary(snap, date = "2026-12-29")
        assertEquals(0, summary.completedTodayCount)
        assertNull(summary.score)
        assertEquals(4, summary.amTotal)
        assertEquals(3, summary.pmTotal)
        assertEquals(4, summary.weeklyTotal)

        val daily = DailyProgressEngine.today(snap, setOf("lookmax"), date = "2026-12-29")
        assertFalse(daily.moduleScores.containsKey("lookmax"))
    }

    @Test
    fun computesAmPmWeeklyScoreAndIsoWeekWindow() {
        // 2026-12-28 is Monday, 2026-12-30 is Wednesday (same ISO week), 2026-12-27 is Sunday (previous week)
        val logs = listOf(
            LocalStore.Entry("lm_am_cleanse", "2026-12-30", 1.0, "done", ""),
            LocalStore.Entry("lm_am_moisturize", "2026-12-30", 1.0, "done", ""),
            LocalStore.Entry("lm_am_spf", "2026-12-30", 1.0, "done", ""),
            LocalStore.Entry("lm_am_groom", "2026-12-30", 1.0, "done", ""),
            LocalStore.Entry("lm_wk_exfoliate", "2026-12-28", 1.0, "done", ""), // Monday -> counts Wed
            LocalStore.Entry("lm_wk_trim", "2026-12-27", 1.0, "done", ""),      // Previous Sunday -> excluded
        )
        val snap = snapshot(logs = logs)
        val summary = LookmaxEngine.summary(snap, date = "2026-12-30")
        assertEquals(4, summary.amDone)
        assertEquals(0, summary.pmDone)
        assertEquals(1, summary.weeklyDone)
        // daily = 4/7 * 85 = 48.57, weekly = 1/4 * 15 = 3.75 -> 52
        assertEquals(52, summary.score)
        assertEquals(4, summary.completedTodayCount)

        val daily = DailyProgressEngine.today(snap, setOf("lookmax"), date = "2026-12-30")
        assertEquals(52, daily.moduleScores["lookmax"])
    }

    @Test
    fun streakToleratesUntouchedToday() {
        val logs = listOf(
            LocalStore.Entry("lm_am_spf", "2026-12-27", 1.0, "done", ""),
            LocalStore.Entry("lm_am_spf", "2026-12-28", 1.0, "done", ""),
        )
        val summary = LookmaxEngine.summary(snapshot(logs = logs), date = "2026-12-29")
        assertEquals(2, summary.streak)
    }

    @Test
    fun validatesLookmaxEntitiesAndRejectsInvalidValues() {
        LookmaxDefaults.defaultItems("2026-12-29").forEach { item ->
            assertNotNull("Default item failed validation: ${item.optString("id")}", LocalStoreValidation.sanitizeEntity("lookmax_item", item))
        }
        assertNull(
            LocalStoreValidation.sanitizeEntity(
                "lookmax_item",
                LocalStore.obj("id" to "bad1", "title" to "Test", "period" to "midnight", "category" to "skincare")
            )
        )
        val validPhoto = LocalStore.obj("id" to "lp1", "angle" to "posture", "date" to "2026-12-29", "photo" to "lookmax_1.jpg")
        assertNotNull(LocalStoreValidation.sanitizeEntity("lookmax_photo", validPhoto))
        val badPhoto = LocalStore.obj("id" to "lp2", "angle" to "jawline", "date" to "2026-12-29", "photo" to "lookmax_2.jpg")
        assertNull(LocalStoreValidation.sanitizeEntity("lookmax_photo", badPhoto))
    }

    @Test
    fun coachAndAiContextStayGroundedAndAggregateOnly() {
        val logs = listOf(LocalStore.Entry("lm_am_spf", "2026-12-29", 1.0, "done", ""))
        val workout = LocalStore.obj("id" to "w1", "date" to "2026-12-29", "name" to "Push", "duration" to 45)
        val snap = snapshot(logs = logs, workouts = listOf(workout))
        val coach = LocalCoachEngine.lookmax(snap, setOf("lookmax", "gym"), 8.0, "2026-12-29")
        assertEquals("POST-WORKOUT CARE", coach.eyebrow)

        val breakdown = DailyProgressEngine.today(snap, setOf("lookmax"), date = "2026-12-29")
        val ctx = AiContextBuilder.buildCoachContext(snap, setOf("lookmax"), breakdown, 1, "2026-12-29", "en")
        assertTrue(ctx.has("careRoutine"))
        val raw = ctx.toString()
        assertFalse("Item titles must never leak to AI context", raw.contains("Gentle cleanser"))
        assertFalse("Item notes must never leak to AI context", raw.contains("Broad-spectrum"))
    }
}

package com.progressone.nativeapp.widget

import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.ui.AppSnapshot
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WidgetDataModelTest {
    @Test fun buildsRhythmItemsCappedAtFourAndPrioritizesPendingAndOverdue() {
        val today = LocalDate.of(2026, 12, 29)
        val todayIso = today.toString()
        val habits = listOf(
            JSONObject().put("id", "h1").put("name", "Read").put("type", "habit").put("target", 1.0),
            JSONObject().put("id", "h2").put("name", "Water").put("type", "counter").put("target", 8.0),
            JSONObject().put("id", "h3").put("name", "Walk").put("type", "habit").put("target", 1.0),
            JSONObject().put("id", "h4").put("name", "Meditate").put("type", "habit").put("target", 1.0),
        )
        val logs = listOf(
            LocalStore.Entry("h1", todayIso, 1.0, "done", ""),
            LocalStore.Entry("h2", todayIso, 5.0, "done", ""),
        )
        val tasks = listOf(
            JSONObject().put("id", "t1").put("name", "Overdue bill").put("due", "2026-12-20").put("done", false),
            JSONObject().put("id", "t2").put("name", "Today task").put("due", todayIso).put("done", false),
        )
        val snapshot = AppSnapshot(
            trackers = habits,
            tasks = tasks,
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
            sleeps = emptyList(),
            gymTemplates = emptyList(),
            gymWorkouts = emptyList(),
            logs = logs,
            goalGrade = 7.0,
            monthBudget = 0.0,
        )
        val model = WidgetSnapshotBuilder.build(
            snapshot = snapshot,
            enabledModules = setOf("track", "tasks"),
            sleepTargetHours = 8.0,
            today = today,
            lang = "en",
        )
        assertEquals(1, model.habitsDone)
        assertEquals(4, model.habitsTotal)
        assertEquals(2, model.openTasks)
        assertEquals(4, model.rhythmItems.size)
        // Pending habits appear before completed habit h1
        assertFalse(model.rhythmItems.first().done)
        assertTrue(model.rhythmItems.any { it.id == "h2" && it.isCounter && it.badge == "5/8" })
        assertTrue(model.rhythmItems.any { it.id == "t1" && it.overdue && it.badge == "OVERDUE" })
    }
}

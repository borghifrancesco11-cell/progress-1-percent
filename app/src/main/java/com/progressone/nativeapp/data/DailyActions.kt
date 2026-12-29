package com.progressone.nativeapp.data

import org.json.JSONObject

/** Shared mutation helpers reused by TodayScreen cockpit, TrackScreen & TasksScreen. */
object TrackActions {
    /**
     * Toggles a habit or advances a counter/duration/target goal for [today].
     * Returns true if handled immediately, false if caller should open a manual editor.
     */
    fun quickToggleOrStep(
        store: LocalStore,
        goal: JSONObject,
        today: String = Metrics.day(),
        which: String = "plus",
        manualValue: Double? = null
    ): Boolean {
        val id = goal.optString("id")
        if (id.isBlank()) return false
        val currentHistory = store.entries(id)
        val entry = currentHistory.firstOrNull { it.date == today }
        val value = entry?.value ?: 0.0
        val type = goal.optString("type", "habit")
        when {
            goal.optBoolean("bad") -> when (which) {
                "confirm" -> store.saveEntry(id, today, manualValue ?: value, "done", entry?.notes.orEmpty())
                "plus" -> store.saveEntry(id, today, SmartCounter.corrected(value, 1.0), "pending", entry?.notes.orEmpty())
                "minus" -> if (value > 0.0) {
                    store.saveEntry(id, today, SmartCounter.corrected(value, -1.0), "pending", entry?.notes.orEmpty())
                }
            }
            type == "habit" -> {
                if (Metrics.completion(goal, currentHistory)) store.deleteEntry(id, today)
                else store.saveEntry(id, today, goal.optDouble("target", 1.0).coerceAtLeast(1.0), "done")
            }
            type in listOf("counter", "duration", "target") -> {
                val next = SmartCounter.next(goal, currentHistory, today, if (which == "minus") -1 else 1)
                store.saveEntry(id, today, next, "done", entry?.notes.orEmpty())
            }
            else -> return false
        }
        return true
    }

    fun createStarterHabit(
        store: LocalStore,
        name: String,
        type: String = "habit",
        target: Double = 1.0,
        unit: String = "",
        step: Double = 1.0
    ): String {
        val obj = LocalStore.obj(
            "name" to name.trim(),
            "type" to type,
            "target" to target.coerceAtLeast(1.0),
            "step" to step.coerceAtLeast(0.5),
            "unit" to unit,
            "frequency" to "daily",
            "bad" to false,
            "archived" to false
        )
        store.put("tracker", obj)
        return obj.optString("id")
    }
}

object TaskActions {
    fun toggleDone(store: LocalStore, task: JSONObject, checked: Boolean, today: String = Metrics.day()) {
        val updated = JSONObject(task.toString())
        if (checked) TaskHistory.markCompleted(updated, today)
        else TaskHistory.markPending(updated, today)
        store.put("task", updated)
    }
}

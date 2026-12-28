package com.progressone.nativeapp.ai

import com.progressone.nativeapp.data.LookmaxEngine
import com.progressone.nativeapp.data.ProgressBreakdown
import com.progressone.nativeapp.data.TaskHistory
import com.progressone.nativeapp.ui.AppSnapshot
import org.json.JSONObject
import kotlin.math.roundToInt

/**
 * Builds a strictly minimized JSON context for explicit "Ask AI" Coach requests.
 * NEVER includes photos, notes, journal text, transactions, grades, garments, or personal identifiers.
 */
object AiContextBuilder {
    fun buildCoachContext(
        snapshot: AppSnapshot,
        enabledModules: Set<String>,
        breakdown: ProgressBreakdown,
        streak: Int,
        date: String,
        language: String
    ): JSONObject {
        val ctx = JSONObject()
        ctx.put("date", date)
        ctx.put("language", if (language == "it") "it" else "en")
        ctx.put("dailyScore", breakdown.score)
        ctx.put("streakDays", streak)

        val moduleScores = JSONObject()
        breakdown.moduleScores.forEach { (k, v) -> moduleScores.put(k, v) }
        ctx.put("moduleScores", moduleScores)

        if ("tasks" in enabledModules) {
            ctx.put("tasksOpen", snapshot.tasks.count { !it.optBoolean("done") })
            ctx.put("tasksOverdue", snapshot.tasks.count { TaskHistory.isOverdue(it, date) })
        }

        if ("food" in enabledModules) {
            val todayMeals = snapshot.foods.filter { it.optString("date") == date }
            ctx.put(
                "foodToday",
                JSONObject()
                    .put("mealCount", todayMeals.size)
                    .put("kcal", todayMeals.sumOf { it.optDouble("kcal", 0.0) }.roundToInt())
                    .put("proteinG", todayMeals.sumOf { it.optDouble("protein", 0.0) }.roundToInt())
                    .put("carbsG", todayMeals.sumOf { it.optDouble("carbs", 0.0) }.roundToInt())
                    .put("fatG", todayMeals.sumOf { it.optDouble("fat", 0.0) }.roundToInt())
            )
        }

        if ("gym" in enabledModules) {
            val lastWorkout = snapshot.gymWorkouts.maxByOrNull { it.optString("date") }
            if (lastWorkout != null) {
                ctx.put(
                    "lastWorkout",
                    JSONObject()
                        .put("date", lastWorkout.optString("date"))
                        .put("durationMin", lastWorkout.optInt("duration", 0))
                        .put("name", lastWorkout.optString("name").take(40))
                )
            }
        }

        if ("sleep" in enabledModules) {
            val lastSleep = snapshot.sleeps.maxByOrNull { it.optString("date") }
            if (lastSleep != null) {
                ctx.put(
                    "lastSleep",
                    JSONObject()
                        .put("date", lastSleep.optString("date"))
                        .put("minutes", lastSleep.optInt("minutes", 0))
                        .put("quality", lastSleep.optInt("quality", 0))
                )
            }
        }

        if ("lookmax" in enabledModules) {
            val lm = LookmaxEngine.summary(snapshot, date, computeStreak = false)
            ctx.put(
                "careRoutine",
                JSONObject()
                    .put("dailyDone", lm.dailyDone)
                    .put("dailyTotal", lm.dailyTotal)
                    .put("weeklyDone", lm.weeklyDone)
                    .put("weeklyTotal", lm.weeklyTotal)
            )
        }

        return ctx
    }
}

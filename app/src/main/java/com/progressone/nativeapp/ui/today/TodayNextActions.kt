package com.progressone.nativeapp.ui.today

import com.progressone.nativeapp.data.LookmaxEngine
import com.progressone.nativeapp.data.Metrics
import com.progressone.nativeapp.data.SleepUtils
import com.progressone.nativeapp.data.TaskHistory
import com.progressone.nativeapp.ui.AppRoute
import com.progressone.nativeapp.ui.AppSnapshot
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class NextAction(
    val id: String,
    val title: String,
    val subtitle: String,
    val route: AppRoute
)

/** Pure JVM selector picking up to [maxItems] contextual or urgent-only priorities from enabled modules. */
fun buildNextActions(
    snapshot: AppSnapshot,
    enabledModules: Set<String>,
    date: String,
    maxItems: Int = 3,
    urgentOnly: Boolean = false,
    sleepTargetHours: Double = 8.0,
    hourOfDay: Int = 12,
): List<NextAction> {
    if (maxItems <= 0) return emptyList()
    val actions = mutableListOf<NextAction>()

    val overdueTasks = snapshot.tasks.count { TaskHistory.isOverdue(it, date) }
    val todayPendingTasks = snapshot.tasks.count {
        !it.optBoolean("done") && TaskHistory.dueDate(it)?.toString() == date
    }

    if (overdueTasks > 0) {
        actions += NextAction(
            id = "overdue_tasks",
            title = "Clear overdue tasks",
            subtitle = if (overdueTasks == 1) "1 overdue task waiting" else "$overdueTasks overdue tasks waiting",
            route = AppRoute.Tasks
        )
    } else if (!urgentOnly && todayPendingTasks > 0) {
        actions += NextAction(
            id = "today_tasks",
            title = "Complete today's tasks",
            subtitle = if (todayPendingTasks == 1) "1 task due today" else "$todayPendingTasks tasks due today",
            route = AppRoute.Tasks
        )
    }

    if (urgentOnly) {
        if ("sleep" in enabledModules) {
            val todaySleep = snapshot.sleeps.firstOrNull { it.optString("date") == date }
            if (todaySleep != null && SleepUtils.score(todaySleep, sleepTargetHours) < 55) {
                actions += NextAction(
                    id = "low_sleep",
                    title = "Protect your energy today",
                    subtitle = "Calibrates today's recovery score",
                    route = AppRoute.Sleep
                )
            }
        }

        if ("school" in enabledModules) {
            val today = runCatching { LocalDate.parse(date) }.getOrNull()
            if (today != null) {
                val urgentDays = snapshot.exams.mapNotNull { exam ->
                    val d = runCatching { LocalDate.parse(exam.optString("date")) }.getOrNull() ?: return@mapNotNull null
                    val diff = ChronoUnit.DAYS.between(today, d).toInt()
                    if (diff in 0..3) diff else null
                }.minOrNull()
                if (urgentDays != null) {
                    actions += NextAction(
                        id = "exam_soon",
                        title = "Upcoming exam",
                        subtitle = if (urgentDays == 0) "Today" else "In $urgentDays days",
                        route = AppRoute.School
                    )
                }
            }
        }

        if ("money" in enabledModules) {
            val month = date.take(7)
            val budget = snapshot.budgetsByMonth[month] ?: snapshot.monthBudget
            val spent = snapshot.transactions
                .filter { it.optString("type") != "income" && it.optString("date").startsWith(month) }
                .sumOf { it.optDouble("amount", 0.0) }
            if (budget.isFinite() && budget > 0.0 && spent > budget) {
                actions += NextAction(
                    id = "budget_over",
                    title = "Monthly budget exceeded",
                    subtitle = "Review spending in Money",
                    route = AppRoute.Money
                )
            }
        }

        if ("lookmax" in enabledModules && hourOfDay >= 18) {
            val lm = LookmaxEngine.summary(snapshot, date, computeStreak = false)
            if (lm.pmTotal > 0 && lm.pmDone < lm.pmTotal) {
                actions += NextAction(
                    id = "lookmax_pm",
                    title = "Finish evening care routine",
                    subtitle = "PM steps still open today",
                    route = AppRoute.Lookmax
                )
            }
        }

        return actions.take(maxItems)
    }

    if ("sleep" in enabledModules && snapshot.sleeps.none { it.optString("date") == date }) {
        actions += NextAction(
            id = "log_sleep",
            title = "Log last night's sleep",
            subtitle = "Calibrates today's recovery score",
            route = AppRoute.Sleep
        )
    }

    if ("food" in enabledModules && snapshot.foods.none { it.optString("date") == date }) {
        actions += NextAction(
            id = "log_meal",
            title = "Log your first meal",
            subtitle = "Snap a photo, search or scan barcode",
            route = AppRoute.Food
        )
    }

    if ("gym" in enabledModules && snapshot.gymWorkouts.none { it.optString("date") == date }) {
        actions += NextAction(
            id = "log_workout",
            title = "Start today's workout",
            subtitle = "Open plan, template or quick photo",
            route = AppRoute.Gym
        )
    }

    val activeGoals = snapshot.trackers.filterNot { it.optBoolean("archived") }
    val (doneGoals, dueGoals) = Metrics.daySummary(activeGoals, snapshot.logs, date)
    if ("track" in enabledModules && dueGoals > doneGoals) {
        val left = dueGoals - doneGoals
        actions += NextAction(
            id = "habit_checkin",
            title = "Check in a habit",
            subtitle = if (left == 1) "1 habit left today" else "$left habits left today",
            route = AppRoute.Track
        )
    }

    if ("money" in enabledModules && snapshot.transactions.none { it.optString("date") == date }) {
        actions += NextAction(
            id = "log_expense",
            title = "Review today's spending",
            subtitle = "Keep monthly budget on track",
            route = AppRoute.Money
        )
    }

    return actions.take(maxItems)
}

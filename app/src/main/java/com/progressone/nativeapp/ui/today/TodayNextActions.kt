package com.progressone.nativeapp.ui.today

import com.progressone.nativeapp.data.Metrics
import com.progressone.nativeapp.data.TaskHistory
import com.progressone.nativeapp.ui.AppRoute
import com.progressone.nativeapp.ui.AppSnapshot

data class NextAction(
    val id: String,
    val title: String,
    val subtitle: String,
    val route: AppRoute
)

/** Pure JVM selector picking up to [maxItems] contextual next actions from enabled modules only. */
fun buildNextActions(
    snapshot: AppSnapshot,
    enabledModules: Set<String>,
    date: String,
    maxItems: Int = 3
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
    } else if (todayPendingTasks > 0) {
        actions += NextAction(
            id = "today_tasks",
            title = "Complete today's tasks",
            subtitle = if (todayPendingTasks == 1) "1 task due today" else "$todayPendingTasks tasks due today",
            route = AppRoute.Tasks
        )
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

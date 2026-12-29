package com.progressone.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.*
import com.progressone.nativeapp.ui.today.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Clean minimal Home (v3.1):
 * 1. Dominant 1% Hero Card (156dp 270° split-arc, bold percentage & streak)
 * 2. Today's Rhythm (interactive 1-tap habits & tasks)
 * 3. Compact Body Pulse Strip (when any body module is enabled)
 * Plus silent urgent-only rows when overdue tasks, imminent exams or budget breaches exist.
 */
@Composable
fun TodayScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    isEnabled: (String) -> Boolean,
    onOpen: (String) -> Unit
) {
    val today = LocalDate.now()
    val todayIso = today.toString()
    val currentHour = LocalTime.now().hour
    val context = LocalContext.current
    val activeGoals = snapshot.trackers.filterNot { it.optBoolean("archived") }
    val reduceMotion = remember(store.revision) { store.setting("reduce_motion", "false") == "true" }
    val enabledIds by produceState<Set<String>>(emptySet(), store.revision) {
        value = withContext(Dispatchers.IO) { store.enabledModuleIds() }
    }
    val (goalsTodayDone, goalsTodayTotal) = Metrics.daySummary(activeGoals, snapshot.logs, todayIso)
    val todayTasksLeft = snapshot.tasks.count {
        !it.optBoolean("done") && (TaskHistory.dueDate(it)?.toString() == todayIso || TaskHistory.isOverdue(it, todayIso))
    }

    val sleepTarget by produceState(8.0, store.revision, enabledIds) {
        value = withContext(Dispatchers.IO) {
            if ("sleep" in enabledIds) {
                (store.setting("sleep_target_hours", "8").toDoubleOrNull() ?: 8.0).coerceIn(4.0, 12.0)
            } else 8.0
        }
    }
    val foodTargetKcal = remember(store.revision) {
        store.setting("food_target_kcal", "2200").toDoubleOrNull() ?: 2200.0
    }
    val socialHasPermission by produceState(false, store.revision, isEnabled("social")) {
        value = if (isEnabled("social")) {
            withContext(Dispatchers.IO) { runCatching { SocialUtils.hasUsagePermission(context) }.getOrDefault(false) }
        } else false
    }
    val socialScore by produceState<Int?>(initialValue = null, store.revision, isEnabled("social"), socialHasPermission) {
        value = if (isEnabled("social") && socialHasPermission) {
            withContext(Dispatchers.IO) { runCatching { SocialUtils.score(context, store) }.getOrNull() }
        } else null
    }

    val homeProgress by produceState<HomeProgressModel?>(
        initialValue = null,
        snapshot, enabledIds, socialScore, sleepTarget, todayIso
    ) {
        if (enabledIds.isNotEmpty()) {
            value = withContext(Dispatchers.Default) {
                HomeProgressEngine.calculate(
                    snapshot = snapshot,
                    enabledModules = enabledIds,
                    socialScore = socialScore,
                    date = todayIso,
                    today = today,
                    sleepTargetHours = sleepTarget,
                    lookbackDays = 365
                )
            }
        }
    }
    val currentHomeProgress = homeProgress?.takeIf {
        it.enabledModules == enabledIds &&
            it.socialScore == socialScore &&
            it.sleepTargetHours == sleepTarget
    }
    val dailyBreakdown = currentHomeProgress?.dailyBreakdown ?: ProgressBreakdown()
    val dailyStreak = currentHomeProgress?.streak ?: 0
    val bodyPulse = remember(snapshot, enabledIds, todayIso, foodTargetKcal, sleepTarget) {
        buildBodyPulseModel(snapshot, enabledIds, todayIso, foodTargetKcal, sleepTarget)
    }
    val synthesisLine = remember(bodyPulse) {
        buildList {
            if (bodyPulse.showNutrition && bodyPulse.todayKcal > 0) add("${bodyPulse.todayKcal} kcal")
            if (bodyPulse.showRecovery && bodyPulse.sleepMinutes != null) {
                add("${bodyPulse.sleepMinutes / 60}h ${bodyPulse.sleepMinutes % 60}m")
            }
            if (bodyPulse.showTraining && bodyPulse.trainedToday) add("${bodyPulse.workoutMinutes}m")
        }.joinToString(" · ")
    }

    val urgentActions = remember(snapshot, enabledIds, todayIso, sleepTarget, currentHour) {
        buildNextActions(
            snapshot = snapshot,
            enabledModules = enabledIds,
            date = todayIso,
            maxItems = 2,
            urgentOnly = true,
            sleepTargetHours = sleepTarget,
            hourOfDay = currentHour
        )
    }

    val dateLabel = remember(todayIso, AppLocalization.currentLanguage) {
        today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", AppLocalization.locale))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = SpaceSm),
        verticalArrangement = Arrangement.spacedBy(SpaceMd)
    ) {
        // 1. Dominant 1% Hero Card
        item {
            TodayHeroCard(
                dateLabel = dateLabel,
                dailyBreakdown = dailyBreakdown,
                dailyStreak = dailyStreak,
                goalsTodayDone = goalsTodayDone,
                goalsTodayTotal = goalsTodayTotal,
                todayTasksLeft = todayTasksLeft,
                synthesisLine = synthesisLine,
                reduceMotion = reduceMotion,
                onOpenCalendar = { onOpen(AppRoute.Life(LifeTab.CALENDAR).key) }
            )
        }

        // 2. Today's Rhythm (1-tap habits & tasks)
        item {
            TodayRhythmCard(
                store = store,
                habits = snapshot.trackers,
                logs = snapshot.logs,
                tasks = snapshot.tasks,
                todayIso = todayIso,
                onManageHabits = { onOpen(AppRoute.Life(LifeTab.HABITS).key) },
                onOpenTasks = { onOpen(AppRoute.Life(LifeTab.TASKS).key) }
            )
        }

        // 3. Compact Body Pulse Strip
        if (bodyPulse.isVisible) {
            item {
                TodayBodyStrip(
                    model = bodyPulse,
                    onOpenTab = { tab -> onOpen(AppRoute.Body(tab).key) }
                )
            }
        }

        // Silent urgent-only rows (0 on normal days)
        if (urgentActions.isNotEmpty()) {
            items(urgentActions, key = { it.id }) { action ->
                FrostCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpen(action.route.key) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(tr(action.title), style = MaterialTheme.typography.titleSmall)
                            Text(tr(action.subtitle), style = MaterialTheme.typography.bodySmall, color = Mist)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Mist)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

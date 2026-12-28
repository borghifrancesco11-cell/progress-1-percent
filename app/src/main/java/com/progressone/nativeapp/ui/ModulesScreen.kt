package com.progressone.nativeapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.Metrics
import com.progressone.nativeapp.data.SleepUtils
import com.progressone.nativeapp.data.SocialUtils
import java.time.LocalDate
import kotlin.math.roundToInt

private data class ModuleRowItem(
    val title: String,
    val status: String,
    val icon: ImageVector,
    val route: AppRoute
)

/** Unified Modules tab listing all enabled modules with live state + quick shortcut to Settings. */
@Composable
fun ModulesScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    isEnabled: (String) -> Boolean,
    onOpen: (AppRoute) -> Unit
) {
    val todayIso = LocalDate.now().toString()
    val month = todayIso.take(7)
    val activeGoals = snapshot.trackers.filterNot { it.optBoolean("archived") }
    val (goalsDone, goalsTotal) = Metrics.daySummary(activeGoals, snapshot.logs, todayIso)
    val tasksLeft = snapshot.tasks.count { !it.optBoolean("done") }
    val mealsToday = snapshot.foods.filter { it.optString("date") == todayIso }
    val workoutsWeek = snapshot.gymWorkouts.count {
        it.optString("date") >= LocalDate.now().minusDays(6).toString()
    }
    val lastSleep = remember(snapshot.sleeps) { SleepUtils.lastNight(snapshot.sleeps) }
    val socialSummary = remember(store.revision) { SocialUtils.summary(store) }
    val avgGrade = remember(snapshot.grades) { Metrics.weightedAverage(snapshot.grades) }
    val spentMonth = remember(snapshot.transactions, month) {
        snapshot.transactions.filter { it.str("type") != "income" && it.str("date").startsWith(month) }
            .sumOf { it.num("amount") }
    }

    val allRows = buildList {
        add(
            ModuleRowItem(
                "Tracker",
                if (goalsTotal == 0) tr("No goals due today") else "$goalsDone/$goalsTotal ${tr("goals")}",
                Icons.Rounded.TrackChanges,
                AppRoute.Track
            )
        )
        add(
            ModuleRowItem(
                "Tasks",
                if (tasksLeft == 0) tr("All done") else trf("%d left today", tasksLeft),
                Icons.Rounded.Checklist,
                AppRoute.Tasks
            )
        )
        if (isEnabled("food")) add(
            ModuleRowItem(
                "Food",
                if (mealsToday.isEmpty()) tr("No meal yet")
                else "${mealsToday.size} ${tr(if (mealsToday.size != 1) "meals" else "meal")} · ${mealsToday.sumOf { it.optDouble("kcal", 0.0) }.roundToInt()} kcal",
                Icons.Rounded.Restaurant,
                AppRoute.Food
            )
        )
        if (isEnabled("gym")) add(
            ModuleRowItem(
                "Gym",
                if (workoutsWeek > 0) trf("%d this week", workoutsWeek) else tr("Start"),
                Icons.Rounded.FitnessCenter,
                AppRoute.Gym
            )
        )
        if (isEnabled("sleep")) add(
            ModuleRowItem(
                "Sleep",
                lastSleep?.let { SleepUtils.formatDuration(it.optInt("minutes")) } ?: tr("Log"),
                Icons.Rounded.Bedtime,
                AppRoute.Sleep
            )
        )
        if (isEnabled("school")) add(
            ModuleRowItem(
                "School",
                avgGrade?.let { trf("Avg %.1f", it) } ?: tr("Add subject"),
                Icons.Rounded.School,
                AppRoute.School
            )
        )
        if (isEnabled("culture")) add(
            ModuleRowItem(
                "Culture",
                tr("PDF audio reader"),
                Icons.AutoMirrored.Rounded.MenuBook,
                AppRoute.Culture
            )
        )
        if (isEnabled("money")) add(
            ModuleRowItem(
                "Money",
                if (spentMonth > 0) "${euro(spentMonth)} ${tr("this month")}" else tr("Add expense"),
                Icons.Rounded.AccountBalanceWallet,
                AppRoute.Money
            )
        )
        if (isEnabled("wardrobe")) add(
            ModuleRowItem(
                "Wardrobe",
                if (snapshot.garments.isNotEmpty()) trf("%d garments", snapshot.garments.size) else tr("Build it"),
                Icons.Rounded.Checkroom,
                AppRoute.Wardrobe
            )
        )
        if (isEnabled("social")) add(
            ModuleRowItem(
                "Social monitor",
                tr(socialSummary),
                Icons.Rounded.SelfImprovement,
                AppRoute.Social
            )
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = SpaceMd),
        verticalArrangement = Arrangement.spacedBy(SpaceSm)
    ) {
        item {
            PageHeading("WORKSPACE", "Modules", "Only enabled modules appear here")
        }
        items(allRows, key = { it.route.key }) { item ->
            FrostCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpen(item.route) }) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SpaceMd)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(RadiusSm))
                            .background(GlassLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(item.icon, contentDescription = null, tint = Ice, modifier = Modifier.size(22.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(tr(item.title), style = MaterialTheme.typography.titleSmall)
                        Text(item.status, style = MaterialTheme.typography.bodySmall, color = Mist)
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Mist)
                }
            }
        }
        item {
            Spacer(Modifier.height(SpaceSm))
            OutlinedButton(
                onClick = { onOpen(AppRoute.Settings) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(RadiusSm)
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(SpaceSm))
                Text(tr("Manage modules in Settings"))
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

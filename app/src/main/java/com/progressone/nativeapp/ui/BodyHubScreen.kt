package com.progressone.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.HealthConnectSync
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.SleepUtils
import java.time.LocalDate
import kotlin.math.roundToInt

/** Unified Body Hub merging Nutrition (Food), Training (Gym) & Sleep with a shared Body Pulse strip. */
@Composable
fun BodyHubScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    isEnabled: (String) -> Boolean,
    initialTab: BodyTab = BodyTab.NUTRITION,
    onOpenLegacy: (String) -> Unit
) {
    val availableTabs = remember(isEnabled("food"), isEnabled("gym"), isEnabled("sleep")) {
        BodyTab.entries.filter { isEnabled(it.moduleId) }
    }
    var selectedName by rememberSaveable(initialTab) { mutableStateOf(initialTab.name) }
    val activeTab = availableTabs.firstOrNull { it.name == selectedName } ?: availableTabs.firstOrNull() ?: return

    val todayIso = LocalDate.now().toString()
    val foodTarget = remember(store.revision) {
        store.setting("food_target_kcal", "2200").toDoubleOrNull() ?: 2200.0
    }
    val sleepTarget = remember(store.revision) {
        (store.setting("sleep_target_hours", "8").toDoubleOrNull() ?: 8.0).coerceIn(4.0, 12.0)
    }
    val todayKcal = remember(snapshot.foods, todayIso) {
        snapshot.foods.filter { it.optString("date") == todayIso }.sumOf { it.optDouble("kcal", 0.0) }.roundToInt()
    }
    val todayWorkout = remember(snapshot.gymWorkouts, todayIso) {
        snapshot.gymWorkouts.firstOrNull { it.optString("date") == todayIso }
    }
    val todaySleep = remember(snapshot.sleeps, todayIso) {
        snapshot.sleeps.firstOrNull { it.optString("date") == todayIso }
    }
    val watchSynced = remember(snapshot.biometrics, todaySleep, todayIso) {
        snapshot.biometrics.any { it.optString("date") == todayIso } ||
            (todaySleep != null && HealthConnectSync.isWatchEntry(todaySleep))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Shared 1-line Body Pulse Strip when >= 2 body modules are enabled
        if (availableTabs.size >= 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = SpaceXs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SpaceSm)
            ) {
                if (isEnabled("food")) {
                    Text(
                        "${todayKcal}/${foodTarget.roundToInt()} kcal",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activeTab == BodyTab.NUTRITION) Ice else Mist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isEnabled("food") && (isEnabled("gym") || isEnabled("sleep"))) {
                    Text("·", style = MaterialTheme.typography.labelSmall, color = Mist)
                }
                if (isEnabled("gym")) {
                    val label = if (todayWorkout != null) {
                        "${todayWorkout.optString("name", tr("Workout")).take(16)} ✓"
                    } else tr("Rest / Ready")
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (activeTab == BodyTab.TRAINING) Ice else Mist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isEnabled("gym") && isEnabled("sleep")) {
                    Text("·", style = MaterialTheme.typography.labelSmall, color = Mist)
                }
                if (isEnabled("sleep")) {
                    val sleepLabel = todaySleep?.let {
                        val min = it.optInt("minutes", 0)
                        "${min / 60}h ${min % 60}m · ${SleepUtils.score(it, sleepTarget)}%"
                    } ?: tr("No sleep")
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            sleepLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (activeTab == BodyTab.SLEEP) Ice else Mist,
                            maxLines = 1
                        )
                        if (watchSynced) {
                            Icon(Icons.Rounded.Watch, contentDescription = null, tint = Mint, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }
        if (availableTabs.size > 1) {
            HubTabBar(
                tabs = availableTabs.map { it to it.label },
                selected = activeTab,
                onSelect = { selectedName = it.name }
            )
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                BodyTab.NUTRITION -> FoodScreen(store, snapshot, onOpenLegacy)
                BodyTab.TRAINING -> GymScreen(
                    store = store,
                    snapshot = snapshot,
                    onBack = { onOpenLegacy(AppRoute.Today.key) },
                    onOpen = onOpenLegacy
                )
                BodyTab.SLEEP -> SleepScreen(store, snapshot)
            }
        }
    }
}

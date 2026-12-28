package com.progressone.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.LocalStore

/** Unified Progress tab merging Calendar (heatmap/streak), Summary, and Challenges. */
@Composable
fun ProgressHubScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    isEnabled: (String) -> Boolean,
    initialTab: ProgressTab = ProgressTab.CALENDAR,
    onOpenRoute: (AppRoute) -> Unit
) {
    val availableTabs = remember(isEnabled("challenges")) {
        ProgressTab.entries.filter { tab ->
            tab != ProgressTab.CHALLENGES || isEnabled("challenges")
        }
    }
    var selectedName by rememberSaveable(initialTab) { mutableStateOf(initialTab.name) }
    val activeTab = availableTabs.firstOrNull { it.name == selectedName } ?: availableTabs.first()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = SpaceSm),
            horizontalArrangement = Arrangement.spacedBy(SpaceSm)
        ) {
            availableTabs.forEach { tab ->
                FilterChip(
                    selected = tab == activeTab,
                    onClick = { selectedName = tab.name },
                    label = { Text(tr(tab.label)) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                )
            }
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                ProgressTab.CALENDAR -> CalendarScreen(store = store, snapshot = snapshot)
                ProgressTab.SUMMARY -> SummaryScreen(
                    store = store,
                    snapshot = snapshot,
                    showSchool = isEnabled("school"),
                    showWardrobe = isEnabled("wardrobe"),
                    showMoney = isEnabled("money"),
                    showChallenges = isEnabled("challenges"),
                    showOutfits = isEnabled("outfits"),
                    onBack = { onOpenRoute(AppRoute.Today) }
                )
                ProgressTab.CHALLENGES -> ChallengesScreen(
                    store = store,
                    snapshot = snapshot,
                    onBack = { onOpenRoute(AppRoute.Today) }
                )
            }
        }
    }
}

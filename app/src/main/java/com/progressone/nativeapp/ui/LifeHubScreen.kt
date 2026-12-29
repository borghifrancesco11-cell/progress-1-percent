package com.progressone.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.progressone.nativeapp.data.LocalStore

/** Unified Life Hub merging Calendar, Summary, Habits, Tasks, Challenges, Money & Wardrobe. */
@Composable
fun LifeHubScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    isEnabled: (String) -> Boolean,
    initialTab: LifeTab = LifeTab.CALENDAR,
    focusTaskId: String? = null,
    onTaskFocusHandled: () -> Unit = {},
    onOpenRoute: (AppRoute) -> Unit
) {
    val availableTabs = remember(
        isEnabled("summary"), isEnabled("challenges"), isEnabled("money"), isEnabled("wardrobe")
    ) {
        LifeTab.entries.filter { tab -> tab.moduleId == null || isEnabled(tab.moduleId) }
    }
    var selectedName by rememberSaveable(initialTab) { mutableStateOf(initialTab.name) }
    val activeTab = availableTabs.firstOrNull { it.name == selectedName } ?: availableTabs.first()

    Column(modifier = Modifier.fillMaxSize()) {
        HubTabBar(
            tabs = availableTabs.map { it to it.label },
            selected = activeTab,
            onSelect = { selectedName = it.name }
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                LifeTab.CALENDAR -> CalendarScreen(store = store, snapshot = snapshot)
                LifeTab.SUMMARY -> SummaryScreen(
                    store = store,
                    snapshot = snapshot,
                    showSchool = isEnabled("school"),
                    showWardrobe = isEnabled("wardrobe"),
                    showMoney = isEnabled("money"),
                    showChallenges = isEnabled("challenges"),
                    showOutfits = isEnabled("outfits"),
                    onBack = { onOpenRoute(AppRoute.Today) }
                )
                LifeTab.HABITS -> TrackScreen(
                    store = store,
                    snapshot = snapshot,
                    onChallenges = { selectedName = LifeTab.CHALLENGES.name },
                    showChallenges = isEnabled("challenges")
                )
                LifeTab.TASKS -> TasksScreen(
                    store = store,
                    snapshot = snapshot,
                    focusTaskId = focusTaskId,
                    onTaskFocusHandled = onTaskFocusHandled
                )
                LifeTab.CHALLENGES -> ChallengesScreen(
                    store = store,
                    snapshot = snapshot,
                    onBack = { selectedName = LifeTab.CALENDAR.name }
                )
                LifeTab.MONEY -> FinanceScreen(store, snapshot)
                LifeTab.WARDROBE -> WardrobeScreen(store, snapshot)
            }
        }
    }
}

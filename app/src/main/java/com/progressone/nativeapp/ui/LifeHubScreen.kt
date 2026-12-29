package com.progressone.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.LocalStore

private enum class LifeSection(val label: String) {
    ROUTINE("Routine"),
    HISTORY("History"),
    MONEY("Money"),
    WARDROBE("Wardrobe"),
}

private fun LifeTab.toSection(): LifeSection = when (this) {
    LifeTab.HABITS, LifeTab.TASKS -> LifeSection.ROUTINE
    LifeTab.CALENDAR, LifeTab.SUMMARY, LifeTab.CHALLENGES -> LifeSection.HISTORY
    LifeTab.MONEY -> LifeSection.MONEY
    LifeTab.WARDROBE -> LifeSection.WARDROBE
}

/**
 * Clean 4-tab Life Hub organizing the 7 LifeTab routes into calm Material 3 groups:
 * - Routine (Habits | Tasks)
 * - History (Calendar | Summary | Challenges)
 * - Money (optional)
 * - Wardrobe (optional)
 */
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
    val summaryEnabled = isEnabled("summary")
    val challengesEnabled = isEnabled("challenges")
    val moneyEnabled = isEnabled("money")
    val wardrobeEnabled = isEnabled("wardrobe")

    val sections = remember(moneyEnabled, wardrobeEnabled) {
        buildList {
            add(LifeSection.ROUTINE)
            add(LifeSection.HISTORY)
            if (moneyEnabled) add(LifeSection.MONEY)
            if (wardrobeEnabled) add(LifeSection.WARDROBE)
        }
    }

    var selectedSectionName by rememberSaveable { mutableStateOf(initialTab.toSection().name) }
    var selectedRoutineTabName by rememberSaveable {
        mutableStateOf(if (initialTab == LifeTab.TASKS) LifeTab.TASKS.name else LifeTab.HABITS.name)
    }
    var selectedHistoryTabName by rememberSaveable {
        mutableStateOf(
            when (initialTab) {
                LifeTab.SUMMARY -> LifeTab.SUMMARY.name
                LifeTab.CHALLENGES -> LifeTab.CHALLENGES.name
                else -> LifeTab.CALENDAR.name
            }
        )
    }

    LaunchedEffect(initialTab) {
        selectedSectionName = initialTab.toSection().name
        when (initialTab) {
            LifeTab.HABITS, LifeTab.TASKS -> selectedRoutineTabName = initialTab.name
            LifeTab.CALENDAR, LifeTab.SUMMARY, LifeTab.CHALLENGES -> selectedHistoryTabName = initialTab.name
            else -> Unit
        }
    }

    val activeSection = sections.firstOrNull { it.name == selectedSectionName } ?: LifeSection.ROUTINE

    val historySubTabs = remember(summaryEnabled, challengesEnabled) {
        buildList {
            add(LifeTab.CALENDAR to "Calendar")
            if (summaryEnabled) add(LifeTab.SUMMARY to "Summary")
            if (challengesEnabled) add(LifeTab.CHALLENGES to "Challenges")
        }
    }
    val routineSubTabs = remember {
        listOf(
            LifeTab.HABITS to "Habits",
            LifeTab.TASKS to "Tasks",
        )
    }

    val activeTab = when (activeSection) {
        LifeSection.ROUTINE -> if (selectedRoutineTabName == LifeTab.TASKS.name) LifeTab.TASKS else LifeTab.HABITS
        LifeSection.HISTORY -> historySubTabs.firstOrNull { it.first.name == selectedHistoryTabName }?.first ?: LifeTab.CALENDAR
        LifeSection.MONEY -> LifeTab.MONEY
        LifeSection.WARDROBE -> LifeTab.WARDROBE
    }

    Column(modifier = Modifier.fillMaxSize()) {
        HubTabBar(
            tabs = sections.map { it to it.label },
            selected = activeSection,
            onSelect = { selectedSectionName = it.name }
        )
        when (activeSection) {
            LifeSection.ROUTINE -> {
                SegmentedTabRow(
                    options = routineSubTabs,
                    selected = activeTab,
                    onSelect = { selectedRoutineTabName = it.name },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = SpaceXs)
                )
            }
            LifeSection.HISTORY -> if (historySubTabs.size > 1) {
                SegmentedTabRow(
                    options = historySubTabs,
                    selected = activeTab,
                    onSelect = { selectedHistoryTabName = it.name },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = SpaceXs)
                )
            }
            else -> Unit
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                LifeTab.CALENDAR -> CalendarScreen(store = store, snapshot = snapshot)
                LifeTab.SUMMARY -> SummaryScreen(
                    store = store,
                    snapshot = snapshot,
                    showSchool = isEnabled("school"),
                    showWardrobe = wardrobeEnabled,
                    showMoney = moneyEnabled,
                    showChallenges = challengesEnabled,
                    showOutfits = isEnabled("outfits"),
                    onBack = { onOpenRoute(AppRoute.Today) }
                )
                LifeTab.HABITS -> TrackScreen(
                    store = store,
                    snapshot = snapshot,
                    onChallenges = {
                        selectedSectionName = LifeSection.HISTORY.name
                        selectedHistoryTabName = LifeTab.CHALLENGES.name
                    },
                    showChallenges = challengesEnabled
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
                    onBack = {
                        selectedSectionName = LifeSection.HISTORY.name
                        selectedHistoryTabName = LifeTab.CALENDAR.name
                    }
                )
                LifeTab.MONEY -> FinanceScreen(store, snapshot)
                LifeTab.WARDROBE -> WardrobeScreen(store, snapshot)
            }
        }
    }
}

package com.progressone.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.progressone.nativeapp.data.LocalStore

/** Unified Mind Hub merging Sophia Daily Knowledge Studio, PDF Library, School & Digital Focus. */
@Composable
fun MindHubScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    isEnabled: (String) -> Boolean,
    initialTab: MindTab = MindTab.KNOWLEDGE,
    onOpenLesson: (String) -> Unit
) {
    val availableTabs = remember(isEnabled("knowledge"), isEnabled("culture"), isEnabled("school"), isEnabled("social")) {
        MindTab.entries.filter { isEnabled(it.moduleId) }
    }
    var selectedName by rememberSaveable(initialTab) { mutableStateOf(initialTab.name) }
    val activeTab = availableTabs.firstOrNull { it.name == selectedName } ?: availableTabs.firstOrNull() ?: return

    Column(modifier = Modifier.fillMaxSize()) {
        if (availableTabs.size > 1) {
            HubTabBar(
                tabs = availableTabs.map { it to it.label },
                selected = activeTab,
                onSelect = { selectedName = it.name }
            )
        }
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                MindTab.KNOWLEDGE -> KnowledgeScreen(store = store, snapshot = snapshot, onOpenLesson = onOpenLesson)
                MindTab.LIBRARY -> CultureScreen(store = store)
                MindTab.SCHOOL -> SchoolScreen(store = store, snapshot = snapshot)
                MindTab.FOCUS -> SocialScreen(store = store)
            }
        }
    }
}

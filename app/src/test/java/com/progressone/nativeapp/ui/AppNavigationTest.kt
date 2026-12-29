package com.progressone.nativeapp.ui

import com.progressone.nativeapp.ui.today.buildNextActions
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class AppNavigationTest {
    @Test fun legacyRoutesMapToUnifiedHubs() {
        assertEquals(AppRoute.Today, AppRoute.fromLegacyRoute(""))
        assertEquals(AppRoute.Today, AppRoute.fromLegacyRoute("today"))
        assertEquals(AppRoute.Today, AppRoute.fromLegacyRoute("modules"))
        assertEquals(AppRoute.Today, AppRoute.fromLegacyRoute("lookmax"))
        assertEquals(AppRoute.Today, AppRoute.fromLegacyRoute("lookmaxing"))
        assertEquals(AppRoute.Today, AppRoute.fromLegacyRoute("care"))
        assertEquals(AppRoute.Body(BodyTab.NUTRITION), AppRoute.fromLegacyRoute("food"))
        assertEquals(AppRoute.Body(BodyTab.TRAINING), AppRoute.fromLegacyRoute("gym"))
        assertEquals(AppRoute.Body(BodyTab.SLEEP), AppRoute.fromLegacyRoute("sleep"))
        assertEquals(AppRoute.Mind(MindTab.KNOWLEDGE), AppRoute.fromLegacyRoute("knowledge"))
        assertEquals(AppRoute.Mind(MindTab.KNOWLEDGE), AppRoute.fromLegacyRoute("sophia"))
        assertEquals(AppRoute.Mind(MindTab.LIBRARY), AppRoute.fromLegacyRoute("culture"))
        assertEquals(AppRoute.Mind(MindTab.SCHOOL), AppRoute.fromLegacyRoute("school"))
        assertEquals(AppRoute.Mind(MindTab.FOCUS), AppRoute.fromLegacyRoute("social"))
        assertEquals(AppRoute.Life(LifeTab.CALENDAR), AppRoute.fromLegacyRoute("calendar"))
        assertEquals(AppRoute.Life(LifeTab.CALENDAR), AppRoute.fromLegacyRoute("progress"))
        assertEquals(AppRoute.Life(LifeTab.SUMMARY), AppRoute.fromLegacyRoute("summary"))
        assertEquals(AppRoute.Life(LifeTab.HABITS), AppRoute.fromLegacyRoute("track"))
        assertEquals(AppRoute.Life(LifeTab.TASKS), AppRoute.fromLegacyRoute("tasks"))
        assertEquals(AppRoute.Life(LifeTab.CHALLENGES), AppRoute.fromLegacyRoute("challenges"))
        assertEquals(AppRoute.Life(LifeTab.MONEY), AppRoute.fromLegacyRoute("money"))
        assertEquals(AppRoute.Life(LifeTab.WARDROBE), AppRoute.fromLegacyRoute("wardrobe"))
        assertEquals(AppRoute.KnowledgeReader("phil_control"), AppRoute.fromLegacyRoute("knowledge_reader:phil_control"))
        assertEquals(AppRoute.Today, AppRoute.fromLegacyRoute("unknown_route"))
    }

    @Test fun disabledModulesAreBlockedFromUiAndQuickAdd() {
        val enabled: (String) -> Boolean = { it == "track" || it == "food" || it == "knowledge" }
        assertTrue(AppRoute.isAccessible(AppRoute.Body(BodyTab.NUTRITION), enabled))
        assertTrue(AppRoute.isAccessible(AppRoute.Mind(MindTab.KNOWLEDGE), enabled))
        assertTrue(AppRoute.isAccessible(AppRoute.Life(LifeTab.TASKS), enabled))
        assertTrue(AppRoute.isAccessible(AppRoute.KnowledgeReader("phil_control"), enabled))
        assertFalse(AppRoute.isAccessible(AppRoute.Body(BodyTab.TRAINING), enabled))
        assertFalse(AppRoute.isAccessible(AppRoute.Mind(MindTab.LIBRARY), enabled))
        assertFalse(AppRoute.isAccessible(AppRoute.Life(LifeTab.CHALLENGES), enabled))

        val quickAddIds = QuickAddCatalog.itemsFor(enabled).map { it.id }
        assertTrue("knowledge" in quickAddIds)
        assertTrue("food" in quickAddIds)
        assertTrue("tasks" in quickAddIds)
        assertFalse("gym" in quickAddIds)
        assertFalse("culture" in quickAddIds)
    }

    @Test fun topLevelTabsAdaptToEnabledPresets() {
        val essential = AppRoute.visibleTopLevelTabs { it == "track" || it == "today" || it == "knowledge" }
        assertEquals(listOf(AppRoute.Today, AppRoute.Mind(MindTab.KNOWLEDGE), AppRoute.Life(LifeTab.CALENDAR)), essential)

        val fitness = AppRoute.visibleTopLevelTabs { it in setOf("track", "today", "knowledge", "food", "gym", "sleep") }
        assertEquals(
            listOf(AppRoute.Today, AppRoute.Body(BodyTab.NUTRITION), AppRoute.Mind(MindTab.KNOWLEDGE), AppRoute.Life(LifeTab.CALENDAR)),
            fitness
        )

        val minimal = AppRoute.visibleTopLevelTabs { it == "track" || it == "today" }
        assertEquals(listOf(AppRoute.Today, AppRoute.Life(LifeTab.CALENDAR)), minimal)
    }

    @Test fun nextActionsCapsAtThreeAndSkipsDisabledModules() {
        val snapshot = AppSnapshot(
            trackers = emptyList(),
            tasks = listOf(JSONObject().put("id", "t1").put("name", "Pay rent").put("due", "2026-12-20").put("done", false)),
            challenges = emptyList(), garments = emptyList(), outfits = emptyList(), wears = emptyList(),
            subjects = emptyList(), grades = emptyList(), exams = emptyList(), transactions = emptyList(),
            packing = emptyList(), wishlist = emptyList(), foods = emptyList(), sleeps = emptyList(),
            gymTemplates = emptyList(), gymWorkouts = emptyList(), logs = emptyList(),
            goalGrade = 7.0, monthBudget = 0.0
        )
        val actions = buildNextActions(snapshot, setOf("track", "tasks", "food", "gym", "sleep"), "2026-12-28", maxItems = 3)
        assertEquals(3, actions.size)
        assertEquals(AppRoute.Life(LifeTab.TASKS), actions.first().route)

        val minimal = buildNextActions(snapshot, setOf("track", "tasks"), "2026-12-28", maxItems = 3)
        assertTrue(minimal.none { it.route is AppRoute.Body })
    }
}

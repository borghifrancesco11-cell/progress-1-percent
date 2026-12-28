package com.progressone.nativeapp.ui

import com.progressone.nativeapp.ui.today.buildNextActions
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class AppNavigationTest {
    @Test fun legacyRoutesMapToTypedRoutes() {
        assertEquals(AppRoute.Today, AppRoute.fromLegacyRoute(""))
        assertEquals(AppRoute.Today, AppRoute.fromLegacyRoute("today"))
        assertEquals(AppRoute.Progress(ProgressTab.CALENDAR), AppRoute.fromLegacyRoute("calendar"))
        assertEquals(AppRoute.Progress(ProgressTab.SUMMARY), AppRoute.fromLegacyRoute("summary"))
        assertEquals(AppRoute.Progress(ProgressTab.CHALLENGES), AppRoute.fromLegacyRoute("challenges"))
        assertEquals(AppRoute.Food, AppRoute.fromLegacyRoute("food"))
        assertEquals(AppRoute.Gym, AppRoute.fromLegacyRoute("gym"))
        assertEquals(AppRoute.Lookmax, AppRoute.fromLegacyRoute("lookmax"))
        assertEquals(AppRoute.Lookmax, AppRoute.fromLegacyRoute("lookmaxing"))
        assertEquals(AppRoute.Lookmax, AppRoute.fromLegacyRoute("care"))
        assertEquals(AppRoute.Today, AppRoute.fromLegacyRoute("modules"))
        assertEquals(AppRoute.Culture, AppRoute.fromLegacyRoute("culture"))
        assertEquals(AppRoute.Tasks, AppRoute.fromLegacyRoute("tasks"))
        assertEquals(AppRoute.Today, AppRoute.fromLegacyRoute("unknown_route"))
    }

    @Test fun disabledModulesAreBlockedFromUiAndQuickAdd() {
        val enabled: (String) -> Boolean = { it == "track" || it == "food" }
        assertTrue(AppRoute.isAccessible(AppRoute.Food, enabled))
        assertTrue(AppRoute.isAccessible(AppRoute.Tasks, enabled))
        assertFalse(AppRoute.isAccessible(AppRoute.Gym, enabled))
        assertFalse(AppRoute.isAccessible(AppRoute.Lookmax, enabled))
        assertFalse(AppRoute.isAccessible(AppRoute.Culture, enabled))
        assertFalse(AppRoute.isAccessible(AppRoute.Progress(ProgressTab.CHALLENGES), enabled))

        val quickAddIds = QuickAddCatalog.itemsFor(enabled).map { it.id }
        assertTrue("food" in quickAddIds)
        assertTrue("tasks" in quickAddIds)
        assertFalse("gym" in quickAddIds)
        assertFalse("lookmax" in quickAddIds)
        assertFalse("culture" in quickAddIds)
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
        assertEquals(AppRoute.Tasks, actions.first().route)

        val minimal = buildNextActions(snapshot, setOf("track", "tasks"), "2026-12-28", maxItems = 3)
        assertTrue(minimal.none { it.route == AppRoute.Food || it.route == AppRoute.Gym || it.route == AppRoute.Sleep })
    }
}

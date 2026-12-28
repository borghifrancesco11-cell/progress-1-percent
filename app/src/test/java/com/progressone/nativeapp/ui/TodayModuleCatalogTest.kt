package com.progressone.nativeapp.ui

import com.progressone.nativeapp.data.LookmaxDefaults
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.ui.today.CultureTileState
import com.progressone.nativeapp.ui.today.HomeDomain
import com.progressone.nativeapp.ui.today.TileTone
import com.progressone.nativeapp.ui.today.buildHomeModuleTiles
import com.progressone.nativeapp.ui.today.buildNextActions
import com.progressone.nativeapp.ui.today.groupHomeModuleTiles
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayModuleCatalogTest {
    private val identityTr: (String) -> String = { it }
    private val identityTrf: (String, Array<out Any>) -> String = { fmt, args -> String.format(java.util.Locale.US, fmt, *args) }

    private fun baseSnapshot(
        tasks: List<JSONObject> = emptyList(),
        foods: List<JSONObject> = emptyList(),
        sleeps: List<JSONObject> = emptyList(),
        exams: List<JSONObject> = emptyList(),
        transactions: List<JSONObject> = emptyList(),
        monthBudget: Double = 0.0,
        pdfBooks: List<JSONObject> = emptyList(),
        logs: List<LocalStore.Entry> = emptyList(),
    ): AppSnapshot = AppSnapshot(
        trackers = emptyList(),
        tasks = tasks,
        challenges = emptyList(),
        garments = emptyList(),
        outfits = emptyList(),
        wears = emptyList(),
        subjects = emptyList(),
        grades = emptyList(),
        exams = exams,
        transactions = transactions,
        packing = emptyList(),
        wishlist = emptyList(),
        foods = foods,
        sleeps = sleeps,
        gymTemplates = emptyList(),
        gymWorkouts = emptyList(),
        logs = logs,
        goalGrade = 7.0,
        monthBudget = monthBudget,
        pdfBooks = pdfBooks,
        lookmaxItems = LookmaxDefaults.defaultItems("2026-12-29"),
    )

    @Test
    fun flatRuleAppliesWhenFourOrFewerEnabledModules() {
        val tiles = buildHomeModuleTiles(
            snapshot = baseSnapshot(),
            enabledModules = setOf("track", "tasks", "food"),
            date = "2026-12-29",
            translate = identityTr,
            translateFmt = identityTrf,
        )
        assertEquals(3, tiles.size)
        val groups = groupHomeModuleTiles(tiles)
        assertEquals(1, groups.size)
        assertNull(groups[0].domain)
        assertTrue("Odd tile count must promote last to wide", groups[0].promoteLastToWide)
    }

    @Test
    fun groupsIntoThreeDomainsAndPromotesOrphans() {
        val all = setOf("track", "tasks", "challenges", "food", "gym", "sleep", "lookmax", "wardrobe", "school", "culture", "money", "social")
        val tiles = buildHomeModuleTiles(
            snapshot = baseSnapshot(
                pdfBooks = listOf(JSONObject().put("id", "b1").put("title", "Book")),
                foods = listOf(JSONObject().put("id", "f1").put("date", "2026-12-29").put("kcal", 500.0)),
            ),
            enabledModules = all,
            date = "2026-12-29",
            socialScore = 84,
            socialHasPermission = true,
            cultureState = CultureTileState(title = "Book", pageIndex = 1, totalPages = 10, isPlaying = true),
            cachedWeatherTempC = 14.2,
            translate = identityTr,
            translateFmt = identityTrf,
        )
        assertEquals(12, tiles.size)
        assertEquals("Playing p.2", tiles.first { it.id == "culture" }.kpiText)
        assertEquals("Score 84", tiles.first { it.id == "social" }.kpiText)
        assertEquals("500 kcal", tiles.first { it.id == "food" }.kpiText)
        assertEquals("Add piece", tiles.first { it.id == "wardrobe" }.kpiText)

        val withGarment = buildHomeModuleTiles(
            snapshot = baseSnapshot().copy(garments = listOf(JSONObject().put("id", "g1").put("name", "Jacket"))),
            enabledModules = setOf("wardrobe"),
            date = "2026-12-29",
            cachedWeatherTempC = 14.2,
            translate = identityTr,
            translateFmt = identityTrf,
        )
        assertEquals("1 pcs · 14°", withGarment.first().kpiText)

        val groups = groupHomeModuleTiles(tiles)
        assertEquals(listOf(HomeDomain.DAILY, HomeDomain.BODY_CARE, HomeDomain.MIND_LIFE), groups.map { it.domain })
        assertTrue("3 Daily tiles -> wide last", groups[0].promoteLastToWide)
        assertTrue("5 Body & Care tiles -> wide last", groups[1].promoteLastToWide)
        assertFalse("4 Mind & Life tiles -> balanced 2x2", groups[2].promoteLastToWide)
    }

    @Test
    fun disabledModulesDisappearCompletely() {
        val tiles = buildHomeModuleTiles(
            snapshot = baseSnapshot(),
            enabledModules = setOf("track", "lookmax"),
            date = "2026-12-29",
            translate = identityTr,
            translateFmt = identityTrf,
        )
        assertEquals(listOf("track", "lookmax"), tiles.map { it.id })
        assertEquals("Start AM", tiles.first { it.id == "lookmax" }.kpiText)
        assertEquals(TileTone.NEUTRAL, tiles.first { it.id == "lookmax" }.tone)
    }

    @Test
    fun urgentOnlyActionsSuppressesRoutineNudgesAndCapsAtTwo() {
        val calm = baseSnapshot()
        assertTrue(
            "No urgent items on calm day",
            buildNextActions(calm, setOf("track", "tasks", "food", "gym", "sleep"), "2026-12-29", maxItems = 2, urgentOnly = true).isEmpty()
        )

        val urgent = baseSnapshot(
            tasks = listOf(JSONObject().put("id", "t1").put("name", "Tax").put("due", "2026-12-20").put("done", false)),
            exams = listOf(JSONObject().put("id", "e1").put("title", "Math").put("date", "2026-12-30")),
            transactions = listOf(JSONObject().put("id", "m1").put("type", "expense").put("amount", 900.0).put("date", "2026-12-29")),
            monthBudget = 500.0,
        )
        val picked = buildNextActions(
            urgent,
            setOf("tasks", "school", "money", "lookmax"),
            "2026-12-29",
            maxItems = 2,
            urgentOnly = true,
            hourOfDay = 20,
        )
        assertEquals(2, picked.size)
        assertEquals(AppRoute.Tasks, picked[0].route)
        assertEquals(AppRoute.School, picked[1].route)

        val eveningOnly = buildNextActions(
            calm,
            setOf("lookmax"),
            "2026-12-29",
            maxItems = 2,
            urgentOnly = true,
            hourOfDay = 19,
        )
        assertEquals(1, eveningOnly.size)
        assertEquals(AppRoute.Lookmax, eveningOnly[0].route)
    }
}

package com.progressone.nativeapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class ProgressTab(val label: String) {
    CALENDAR("Calendar"),
    SUMMARY("Summary"),
    CHALLENGES("Challenges")
}

/** Typed navigation destinations replacing flat string routes across the app shell. */
sealed class AppRoute(val key: String, val moduleId: String? = null) {
    data object Today : AppRoute("today")
    data class Progress(val initialTab: ProgressTab = ProgressTab.CALENDAR) : AppRoute(
        when (initialTab) {
            ProgressTab.CALENDAR -> "calendar"
            ProgressTab.SUMMARY -> "summary"
            ProgressTab.CHALLENGES -> "challenges"
        }
    )
    data object Modules : AppRoute("modules")
    data object Onboarding : AppRoute("onboarding")
    data object Settings : AppRoute("settings")
    data object Track : AppRoute("track", "track")
    data object Tasks : AppRoute("tasks")
    data object Food : AppRoute("food", "food")
    data object Gym : AppRoute("gym", "gym")
    data object Sleep : AppRoute("sleep", "sleep")
    data object Lookmax : AppRoute("lookmax", "lookmax")
    data object Social : AppRoute("social", "social")
    data object School : AppRoute("school", "school")
    data object Culture : AppRoute("culture", "culture")
    data object Money : AppRoute("money", "money")
    data object Wardrobe : AppRoute("wardrobe", "wardrobe")

    val isTopLevelTab: Boolean
        get() = this is Today || this is Progress || this is Settings

    val titleKey: String
        get() = when (this) {
            Today -> "Progress 1%"
            is Progress -> "Progress"
            Modules -> "Modules"
            Onboarding -> "Progress 1%"
            Settings -> "Settings"
            Track -> "Tracker"
            Tasks -> "Tasks"
            Food -> "Food"
            Gym -> "Gym"
            Sleep -> "Sleep"
            Lookmax -> "Care & Look"
            Social -> "Social monitor"
            School -> "School"
            Culture -> "Culture"
            Money -> "Money"
            Wardrobe -> "Wardrobe"
        }

    companion object {
        /** Maps legacy string routes (widget, notifications, Coach, saved state) to typed routes. */
        fun fromLegacyRoute(raw: String?): AppRoute = when (raw?.trim()?.lowercase()) {
            null, "", "today", "home", "modules" -> Today
            "progress", "calendar" -> Progress(ProgressTab.CALENDAR)
            "summary" -> Progress(ProgressTab.SUMMARY)
            "challenges" -> Progress(ProgressTab.CHALLENGES)
            "onboarding" -> Onboarding
            "settings" -> Settings
            "track", "tracker" -> Track
            "tasks", "task" -> Tasks
            "food" -> Food
            "gym" -> Gym
            "sleep" -> Sleep
            "lookmax", "lookmaxing", "care", "grooming" -> Lookmax
            "social" -> Social
            "school" -> School
            "culture" -> Culture
            "money", "finance" -> Money
            "wardrobe" -> Wardrobe
            else -> Today
        }

        /** Enforces progressive disclosure: disabled optional modules cannot be entered from UI. */
        fun isAccessible(route: AppRoute, enabled: (String) -> Boolean): Boolean = when (route) {
            Today, Modules, Settings, Onboarding, Track, Tasks -> true
            is Progress -> if (route.initialTab == ProgressTab.CHALLENGES) enabled("challenges") else true
            else -> route.moduleId == null || enabled(route.moduleId)
        }
    }
}

data class QuickAddItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val route: AppRoute,
    val icon: ImageVector
)

/** Unified quick-add actions shown in the FAB bottom sheet, filtered by enabled modules. */
object QuickAddCatalog {
    fun itemsFor(enabled: (String) -> Boolean): List<QuickAddItem> {
        val candidates = listOf(
            QuickAddItem("food", "Log meal", "Photo AI, Italian catalog or barcode", AppRoute.Food, Icons.Rounded.Restaurant),
            QuickAddItem("gym", "Log workout", "Photo OCR, plan or live session", AppRoute.Gym, Icons.Rounded.FitnessCenter),
            QuickAddItem("sleep", "Log sleep", "Hours, quality and watch sync", AppRoute.Sleep, Icons.Rounded.Bedtime),
            QuickAddItem("lookmax", "Daily care check-in", "AM/PM grooming, skincare & posture", AppRoute.Lookmax, Icons.Rounded.Spa),
            QuickAddItem("tasks", "Add task", "To-do with date and reminder", AppRoute.Tasks, Icons.Rounded.Checklist),
            QuickAddItem("money", "Add expense", "Track budget and cashflow", AppRoute.Money, Icons.Rounded.AccountBalanceWallet),
            QuickAddItem("school", "Add grade or exam", "Weighted average and dates", AppRoute.School, Icons.Rounded.School),
            QuickAddItem("track", "Check in habit", "Update today's tracker", AppRoute.Track, Icons.Rounded.TrackChanges),
            QuickAddItem("culture", "Import PDF", "Offline audio reading with TTS", AppRoute.Culture, Icons.AutoMirrored.Rounded.MenuBook),
        )
        return candidates.filter { AppRoute.isAccessible(it.route, enabled) }
    }
}

package com.progressone.nativeapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class BodyTab(val label: String, val moduleId: String) {
    NUTRITION("Nutrition", "food"),
    TRAINING("Training", "gym"),
    SLEEP("Sleep", "sleep")
}

enum class MindTab(val label: String, val moduleId: String) {
    KNOWLEDGE("Knowledge", "knowledge"),
    LIBRARY("Library", "culture"),
    SCHOOL("School", "school"),
    FOCUS("Focus", "social")
}

enum class LifeTab(val label: String, val moduleId: String?) {
    CALENDAR("Calendar", null),
    SUMMARY("Summary", "summary"),
    HABITS("Habits", "track"),
    TASKS("Tasks", null),
    CHALLENGES("Challenges", "challenges"),
    MONEY("Money", "money"),
    WARDROBE("Wardrobe", "wardrobe")
}

/** Unified typed navigation destinations grouping modules into Today, Body, Mind & Life hubs. */
sealed class AppRoute(val key: String) {
    data object Today : AppRoute("today")
    data class Body(val initialTab: BodyTab = BodyTab.NUTRITION) : AppRoute(initialTab.moduleId)
    data class Mind(val initialTab: MindTab = MindTab.KNOWLEDGE) : AppRoute(
        when (initialTab) {
            MindTab.KNOWLEDGE -> "knowledge"
            MindTab.LIBRARY -> "culture"
            MindTab.SCHOOL -> "school"
            MindTab.FOCUS -> "social"
        }
    )
    data class Life(val initialTab: LifeTab = LifeTab.CALENDAR) : AppRoute(
        when (initialTab) {
            LifeTab.CALENDAR -> "calendar"
            LifeTab.SUMMARY -> "summary"
            LifeTab.HABITS -> "track"
            LifeTab.TASKS -> "tasks"
            LifeTab.CHALLENGES -> "challenges"
            LifeTab.MONEY -> "money"
            LifeTab.WARDROBE -> "wardrobe"
        }
    )
    data class KnowledgeReader(val lessonId: String) : AppRoute("knowledge_reader:$lessonId")
    data object Onboarding : AppRoute("onboarding")
    data object Settings : AppRoute("settings")

    val isTopLevelTab: Boolean
        get() = this is Today || this is Body || this is Mind || this is Life

    val titleKey: String
        get() = when (this) {
            Today -> "Progress 1%"
            is Body -> "Body"
            is Mind -> "Mind"
            is Life -> "Life"
            is KnowledgeReader -> "Lesson"
            Onboarding -> "Progress 1%"
            Settings -> "Settings"
        }

    companion object {
        /** Maps legacy flat route strings (widget, notifications, Coach, saved state) to unified hubs. */
        fun fromLegacyRoute(raw: String?): AppRoute {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.startsWith("knowledge_reader:", ignoreCase = true)) {
                val id = trimmed.substringAfter(':').trim()
                return if (id.isNotBlank()) KnowledgeReader(id) else Mind(MindTab.KNOWLEDGE)
            }
            return when (trimmed.lowercase()) {
                "", "today", "home", "modules", "lookmax", "lookmaxing", "care", "grooming" -> Today
                "body", "food" -> Body(BodyTab.NUTRITION)
                "gym" -> Body(BodyTab.TRAINING)
                "sleep" -> Body(BodyTab.SLEEP)
                "mind", "knowledge", "sophia" -> Mind(MindTab.KNOWLEDGE)
                "culture", "pdf", "library" -> Mind(MindTab.LIBRARY)
                "school" -> Mind(MindTab.SCHOOL)
                "social", "focus" -> Mind(MindTab.FOCUS)
                "life", "progress", "calendar" -> Life(LifeTab.CALENDAR)
                "summary" -> Life(LifeTab.SUMMARY)
                "track", "tracker" -> Life(LifeTab.HABITS)
                "tasks", "task" -> Life(LifeTab.TASKS)
                "challenges" -> Life(LifeTab.CHALLENGES)
                "money", "finance" -> Life(LifeTab.MONEY)
                "wardrobe" -> Life(LifeTab.WARDROBE)
                "onboarding" -> Onboarding
                "settings" -> Settings
                else -> Today
            }
        }

        /** Enforces progressive disclosure: disabled optional modules cannot be entered from UI. */
        fun isAccessible(route: AppRoute, enabled: (String) -> Boolean): Boolean = when (route) {
            Today, Settings, Onboarding -> true
            is Body -> enabled(route.initialTab.moduleId)
            is Mind -> enabled(route.initialTab.moduleId)
            is Life -> route.initialTab.moduleId == null || enabled(route.initialTab.moduleId)
            is KnowledgeReader -> enabled("knowledge")
        }

        /** Adaptive top-level bottom navigation tabs (2–4 tabs, never exposing an empty hub). */
        fun visibleTopLevelTabs(enabled: (String) -> Boolean): List<AppRoute> = buildList {
            add(Today)
            val firstBody = BodyTab.entries.firstOrNull { enabled(it.moduleId) }
            if (firstBody != null) add(Body(firstBody))
            val firstMind = MindTab.entries.firstOrNull { enabled(it.moduleId) }
            if (firstMind != null) add(Mind(firstMind))
            add(Life(LifeTab.CALENDAR))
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
            QuickAddItem("knowledge", "Read today's lesson", "5-min micro-lesson and quiz", AppRoute.Mind(MindTab.KNOWLEDGE), Icons.Rounded.AutoStories),
            QuickAddItem("food", "Log meal", "Photo AI, Italian catalog or barcode", AppRoute.Body(BodyTab.NUTRITION), Icons.Rounded.Restaurant),
            QuickAddItem("gym", "Log workout", "Photo OCR, plan or live session", AppRoute.Body(BodyTab.TRAINING), Icons.Rounded.FitnessCenter),
            QuickAddItem("sleep", "Log sleep", "Hours, quality and watch sync", AppRoute.Body(BodyTab.SLEEP), Icons.Rounded.Bedtime),
            QuickAddItem("tasks", "Add task", "To-do with date and reminder", AppRoute.Life(LifeTab.TASKS), Icons.Rounded.Checklist),
            QuickAddItem("money", "Add expense", "Track budget and cashflow", AppRoute.Life(LifeTab.MONEY), Icons.Rounded.AccountBalanceWallet),
            QuickAddItem("school", "Add grade or exam", "Weighted average and dates", AppRoute.Mind(MindTab.SCHOOL), Icons.Rounded.School),
            QuickAddItem("track", "Check in habit", "Update today's tracker", AppRoute.Life(LifeTab.HABITS), Icons.Rounded.TrackChanges),
            QuickAddItem("culture", "Import PDF", "Offline audio reading with TTS", AppRoute.Mind(MindTab.LIBRARY), Icons.AutoMirrored.Rounded.MenuBook),
        )
        return candidates.filter { AppRoute.isAccessible(it.route, enabled) }
    }
}

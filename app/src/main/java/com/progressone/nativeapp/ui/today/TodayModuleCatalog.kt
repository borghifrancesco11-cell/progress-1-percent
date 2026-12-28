package com.progressone.nativeapp.ui.today

import com.progressone.nativeapp.data.LookmaxEngine
import com.progressone.nativeapp.data.Metrics
import com.progressone.nativeapp.data.SleepUtils
import com.progressone.nativeapp.data.TaskHistory
import com.progressone.nativeapp.ui.AppRoute
import com.progressone.nativeapp.ui.AppSnapshot
import com.progressone.nativeapp.ui.tr
import com.progressone.nativeapp.ui.trf
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

enum class HomeDomain(val labelKey: String) {
    DAILY("DAILY"),
    BODY_CARE("BODY & CARE"),
    MIND_LIFE("MIND & LIFE"),
}

enum class TileTone { NEUTRAL, ACTIVE, COMPLETE, ATTENTION }

data class HomeModuleTile(
    val id: String,
    val domain: HomeDomain,
    val titleKey: String,
    val kpiText: String,
    val progress: Float?,
    val tone: TileTone,
    val isEmpty: Boolean,
    val route: AppRoute,
)

data class HomeModuleGroup(
    val domain: HomeDomain?,
    val tiles: List<HomeModuleTile>,
    val promoteLastToWide: Boolean,
)

data class CultureTileState(
    val title: String = "",
    val pageIndex: Int = 0,
    val totalPages: Int = 0,
    val isPlaying: Boolean = false,
)

/**
 * Pure JVM builder for the unified live Home module hub.
 * Only enabled modules appear; disabled modules disappear completely.
 */
fun buildHomeModuleTiles(
    snapshot: AppSnapshot,
    enabledModules: Set<String>,
    date: String,
    sleepTargetHours: Double = 8.0,
    foodTargetKcal: Double = 0.0,
    socialScore: Int? = null,
    socialHasPermission: Boolean = false,
    socialMasterOn: Boolean = true,
    cultureState: CultureTileState = CultureTileState(),
    cachedWeatherTempC: Double? = null,
    translate: (String) -> String = ::tr,
    translateFmt: (String, Array<out Any>) -> String = { fmt, args -> trf(fmt, *args) },
): List<HomeModuleTile> {
    val today = runCatching { LocalDate.parse(date) }.getOrDefault(LocalDate.now())
    val weekStart = today.minusDays(6).toString()
    val month = date.take(7)
    val tiles = mutableListOf<HomeModuleTile>()

    // --- DAILY ---
    if ("track" in enabledModules) {
        val activeGoals = snapshot.trackers.filterNot { it.optBoolean("archived") }
        val (done, total) = Metrics.daySummary(activeGoals, snapshot.logs, date)
        val ratio = if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else null
        tiles += HomeModuleTile(
            id = "track",
            domain = HomeDomain.DAILY,
            titleKey = "Tracker",
            kpiText = when {
                total == 0 -> translate("No goals due")
                else -> translateFmt("%d/%d done", arrayOf(done, total))
            },
            progress = ratio,
            tone = when {
                total > 0 && done >= total -> TileTone.COMPLETE
                done > 0 -> TileTone.ACTIVE
                else -> TileTone.NEUTRAL
            },
            isEmpty = total == 0 || done == 0,
            route = AppRoute.Track,
        )
    }

    if ("tasks" in enabledModules) {
        val overdue = snapshot.tasks.count { TaskHistory.isOverdue(it, date) }
        val dueToday = snapshot.tasks.filter { TaskHistory.dueDate(it)?.toString() == date }
        val dueDone = dueToday.count { date in TaskHistory.completedDates(it) }
        val dueLeft = (dueToday.size - dueDone).coerceAtLeast(0)
        val doneToday = snapshot.tasks.count { date in TaskHistory.completedDates(it) }
        val progress = if (dueToday.isNotEmpty()) (dueDone.toFloat() / dueToday.size).coerceIn(0f, 1f) else null
        tiles += HomeModuleTile(
            id = "tasks",
            domain = HomeDomain.DAILY,
            titleKey = "Tasks",
            kpiText = when {
                overdue > 0 -> translateFmt("%d overdue", arrayOf(overdue))
                dueLeft > 0 -> translateFmt("%d due", arrayOf(dueLeft))
                doneToday > 0 -> translateFmt("%d done", arrayOf(doneToday))
                else -> translate("Clear · Add")
            },
            progress = progress,
            tone = when {
                overdue > 0 -> TileTone.ATTENTION
                dueToday.isNotEmpty() && dueLeft == 0 -> TileTone.COMPLETE
                dueLeft == 0 && doneToday > 0 -> TileTone.COMPLETE
                dueLeft > 0 -> TileTone.ACTIVE
                else -> TileTone.NEUTRAL
            },
            isEmpty = overdue == 0 && dueLeft == 0 && doneToday == 0,
            route = AppRoute.Tasks,
        )
    }

    if ("challenges" in enabledModules) {
        val activeChallenges = snapshot.challenges.filterNot { it.optBoolean("finished") }
        val activeIds = activeChallenges.mapTo(hashSetOf()) { it.optString("id") }
        val doneToday = snapshot.logs.count {
            it.ownerId in activeIds && it.date == date && it.status == "done"
        }
        val ratio = if (activeChallenges.isNotEmpty()) {
            (doneToday.toFloat() / activeChallenges.size).coerceIn(0f, 1f)
        } else null
        tiles += HomeModuleTile(
            id = "challenges",
            domain = HomeDomain.DAILY,
            titleKey = "Challenges",
            kpiText = if (activeChallenges.isEmpty()) translate("Start one")
            else "$doneToday/${activeChallenges.size}",
            progress = ratio,
            tone = when {
                activeChallenges.isNotEmpty() && doneToday >= activeChallenges.size -> TileTone.COMPLETE
                doneToday > 0 -> TileTone.ACTIVE
                else -> TileTone.NEUTRAL
            },
            isEmpty = activeChallenges.isEmpty() || doneToday == 0,
            route = AppRoute.Progress(com.progressone.nativeapp.ui.ProgressTab.CHALLENGES),
        )
    }

    // --- BODY & CARE ---
    if ("food" in enabledModules) {
        val meals = snapshot.foods.filter { it.optString("date") == date }
        val kcal = meals.sumOf { it.optDouble("kcal", 0.0) }.roundToInt()
        val ratio = if (foodTargetKcal > 0.0 && kcal > 0) {
            (kcal.toDouble() / foodTargetKcal).toFloat().coerceIn(0f, 1f)
        } else null
        val overTarget = foodTargetKcal > 0.0 && kcal > foodTargetKcal * 1.15
        tiles += HomeModuleTile(
            id = "food",
            domain = HomeDomain.BODY_CARE,
            titleKey = "Food",
            kpiText = when {
                kcal > 0 -> "$kcal kcal"
                meals.isNotEmpty() -> translateFmt("%d meals", arrayOf(meals.size))
                else -> translate("Log meal")
            },
            progress = ratio,
            tone = when {
                overTarget -> TileTone.ATTENTION
                meals.isNotEmpty() -> TileTone.COMPLETE
                else -> TileTone.NEUTRAL
            },
            isEmpty = meals.isEmpty(),
            route = AppRoute.Food,
        )
    }

    if ("gym" in enabledModules) {
        val todayWorkouts = snapshot.gymWorkouts.filter { it.optString("date") == date }
        val weekDays = snapshot.gymWorkouts
            .map { it.optString("date") }
            .filter { it >= weekStart && it <= date }
            .toSet().size
        val todayMin = todayWorkouts.sumOf { it.optInt("duration", 0) }
        tiles += HomeModuleTile(
            id = "gym",
            domain = HomeDomain.BODY_CARE,
            titleKey = "Gym",
            kpiText = when {
                todayWorkouts.isNotEmpty() -> translateFmt("Done · %dm", arrayOf(todayMin.coerceAtLeast(1)))
                weekDays > 0 -> translateFmt("%d× wk", arrayOf(weekDays))
                else -> translate("Ready · Start")
            },
            progress = (weekDays.toFloat() / 7f).coerceIn(0f, 1f),
            tone = when {
                todayWorkouts.isNotEmpty() -> TileTone.COMPLETE
                weekDays > 0 -> TileTone.ACTIVE
                else -> TileTone.NEUTRAL
            },
            isEmpty = todayWorkouts.isEmpty() && weekDays == 0,
            route = AppRoute.Gym,
        )
    }

    if ("sleep" in enabledModules) {
        val todaySleep = snapshot.sleeps.firstOrNull { it.optString("date") == date }
        val lastSleep = todaySleep ?: SleepUtils.lastNight(snapshot.sleeps)
        val todayScore = todaySleep?.let { SleepUtils.score(it, sleepTargetHours) }
        tiles += HomeModuleTile(
            id = "sleep",
            domain = HomeDomain.BODY_CARE,
            titleKey = "Sleep",
            kpiText = when {
                todaySleep != null -> "${SleepUtils.formatDuration(todaySleep.optInt("minutes"))} · ${todayScore ?: 0}"
                lastSleep != null -> translateFmt("Last %s", arrayOf(SleepUtils.formatDuration(lastSleep.optInt("minutes"))))
                else -> translate("Log night")
            },
            progress = todayScore?.let { (it / 100f).coerceIn(0f, 1f) },
            tone = when {
                todayScore != null && todayScore < 55 -> TileTone.ATTENTION
                todayScore != null && todayScore >= 70 -> TileTone.COMPLETE
                todaySleep != null -> TileTone.ACTIVE
                else -> TileTone.NEUTRAL
            },
            isEmpty = lastSleep == null,
            route = AppRoute.Sleep,
        )
    }

    if ("lookmax" in enabledModules) {
        val lm = LookmaxEngine.summary(snapshot, date, computeStreak = false)
        val ratio = if (lm.dailyTotal > 0) (lm.dailyDone.toFloat() / lm.dailyTotal).coerceIn(0f, 1f) else null
        tiles += HomeModuleTile(
            id = "lookmax",
            domain = HomeDomain.BODY_CARE,
            titleKey = "Care & Look",
            kpiText = if (lm.dailyTotal > 0 && lm.dailyDone == 0 && lm.completedTodayCount == 0) {
                translate("Start AM")
            } else {
                "${lm.dailyDone}/${lm.dailyTotal}"
            },
            progress = ratio,
            tone = when {
                lm.dailyTotal > 0 && lm.dailyDone >= lm.dailyTotal -> TileTone.COMPLETE
                lm.completedTodayCount > 0 -> TileTone.ACTIVE
                else -> TileTone.NEUTRAL
            },
            isEmpty = lm.completedTodayCount == 0,
            route = AppRoute.Lookmax,
        )
    }

    if ("wardrobe" in enabledModules) {
        val wornToday = snapshot.wears.any { it.optString("date") == date }
        val pcs = snapshot.garments.size
        val tempSuffix = cachedWeatherTempC?.takeIf { it.isFinite() }?.let { " · ${it.roundToInt()}°" }.orEmpty()
        tiles += HomeModuleTile(
            id = "wardrobe",
            domain = HomeDomain.BODY_CARE,
            titleKey = "Wardrobe",
            kpiText = when {
                wornToday -> translate("Outfit logged") + tempSuffix
                pcs > 0 -> translateFmt("%d pcs", arrayOf(pcs)) + tempSuffix
                else -> translate("Add piece")
            },
            progress = null,
            tone = if (wornToday) TileTone.COMPLETE else if (pcs > 0) TileTone.ACTIVE else TileTone.NEUTRAL,
            isEmpty = pcs == 0 && !wornToday,
            route = AppRoute.Wardrobe,
        )
    }

    // --- MIND & LIFE ---
    if ("school" in enabledModules) {
        val upcomingExamDays = snapshot.exams.mapNotNull { exam ->
            val d = runCatching { LocalDate.parse(exam.optString("date")) }.getOrNull() ?: return@mapNotNull null
            val diff = ChronoUnit.DAYS.between(today, d).toInt()
            if (diff in 0..14) diff else null
        }.minOrNull()
        val avg = Metrics.weightedAverage(snapshot.grades)
        val goalGrade = snapshot.goalGrade.takeIf { it.isFinite() && it > 0.0 } ?: 7.0
        tiles += HomeModuleTile(
            id = "school",
            domain = HomeDomain.MIND_LIFE,
            titleKey = "School",
            kpiText = when {
                upcomingExamDays != null -> translateFmt("Exam %dd", arrayOf(upcomingExamDays))
                avg != null -> translateFmt("Avg %.1f", arrayOf(avg))
                else -> translate("Add subject")
            },
            progress = avg?.let { (it / goalGrade).toFloat().coerceIn(0f, 1f) },
            tone = when {
                (upcomingExamDays != null && upcomingExamDays <= 3) || (avg != null && avg < goalGrade) -> TileTone.ATTENTION
                avg != null -> TileTone.COMPLETE
                else -> TileTone.NEUTRAL
            },
            isEmpty = snapshot.subjects.isEmpty() && snapshot.grades.isEmpty() && snapshot.exams.isEmpty(),
            route = AppRoute.School,
        )
    }

    if ("culture" in enabledModules) {
        val pdfCount = snapshot.pdfBooks.size
        val ratio = if (cultureState.totalPages > 0) {
            ((cultureState.pageIndex + 1).toFloat() / cultureState.totalPages).coerceIn(0f, 1f)
        } else null
        tiles += HomeModuleTile(
            id = "culture",
            domain = HomeDomain.MIND_LIFE,
            titleKey = "Culture",
            kpiText = when {
                cultureState.isPlaying -> translateFmt("Playing p.%d", arrayOf(cultureState.pageIndex + 1))
                pdfCount > 0 -> translateFmt("%d PDFs", arrayOf(pdfCount))
                else -> translate("Import PDF")
            },
            progress = ratio,
            tone = when {
                cultureState.isPlaying -> TileTone.ACTIVE
                pdfCount > 0 -> TileTone.NEUTRAL
                else -> TileTone.NEUTRAL
            },
            isEmpty = pdfCount == 0 && !cultureState.isPlaying,
            route = AppRoute.Culture,
        )
    }

    if ("money" in enabledModules) {
        val spent = snapshot.transactions
            .filter { it.optString("type") != "income" && it.optString("date").startsWith(month) }
            .sumOf { it.optDouble("amount", 0.0) }
        val budget = snapshot.budgetsByMonth[month] ?: snapshot.monthBudget
        val hasBudget = budget.isFinite() && budget > 0.0
        val ratio = if (hasBudget) (spent / budget).toFloat().coerceIn(0f, 1f) else null
        tiles += HomeModuleTile(
            id = "money",
            domain = HomeDomain.MIND_LIFE,
            titleKey = "Money",
            kpiText = when {
                hasBudget -> "€${spent.roundToInt()} / €${budget.roundToInt()}"
                spent > 0 -> "€${spent.roundToInt()}"
                else -> translate("Log expense")
            },
            progress = ratio,
            tone = when {
                hasBudget && spent > budget -> TileTone.ATTENTION
                hasBudget && spent <= budget * 0.8 && spent > 0 -> TileTone.COMPLETE
                spent > 0 -> TileTone.ACTIVE
                else -> TileTone.NEUTRAL
            },
            isEmpty = spent <= 0.0 && !hasBudget,
            route = AppRoute.Money,
        )
    }

    if ("social" in enabledModules) {
        tiles += HomeModuleTile(
            id = "social",
            domain = HomeDomain.MIND_LIFE,
            titleKey = "Social",
            kpiText = when {
                !socialMasterOn -> translate("Paused")
                !socialHasPermission -> translate("Allow access")
                socialScore != null -> translateFmt("Score %d", arrayOf(socialScore))
                else -> translate("Allow access")
            },
            progress = socialScore?.takeIf { socialMasterOn && socialHasPermission }?.let { (it / 100f).coerceIn(0f, 1f) },
            tone = when {
                !socialMasterOn -> TileTone.NEUTRAL
                socialScore != null && socialScore < 60 -> TileTone.ATTENTION
                socialScore != null && socialScore >= 80 -> TileTone.COMPLETE
                socialScore != null -> TileTone.ACTIVE
                else -> TileTone.NEUTRAL
            },
            isEmpty = !socialHasPermission,
            route = AppRoute.Social,
        )
    }

    return tiles
}

/**
 * Adaptive flat rule (<= 4 enabled tiles = single clean grid, no domain headers)
 * and orphan prevention (odd count promotes last tile to a full-width strip).
 */
fun groupHomeModuleTiles(tiles: List<HomeModuleTile>): List<HomeModuleGroup> {
    if (tiles.isEmpty()) return emptyList()
    if (tiles.size <= 4) {
        return listOf(
            HomeModuleGroup(
                domain = null,
                tiles = tiles,
                promoteLastToWide = tiles.size % 2 == 1,
            )
        )
    }
    return HomeDomain.entries.mapNotNull { domain ->
        val domainTiles = tiles.filter { it.domain == domain }
        if (domainTiles.isEmpty()) null
        else HomeModuleGroup(
            domain = domain,
            tiles = domainTiles,
            promoteLastToWide = domainTiles.size % 2 == 1,
        )
    }
}

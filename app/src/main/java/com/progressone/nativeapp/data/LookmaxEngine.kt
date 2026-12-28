package com.progressone.nativeapp.data

import com.progressone.nativeapp.ui.AppSnapshot
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.math.roundToInt

data class LookmaxSummary(
    val amDone: Int = 0,
    val amTotal: Int = 0,
    val pmDone: Int = 0,
    val pmTotal: Int = 0,
    val weeklyDone: Int = 0,
    val weeklyTotal: Int = 0,
    val dailyDone: Int = 0,
    val dailyTotal: Int = 0,
    val completedTodayCount: Int = 0,
    val score: Int? = null,
    val streak: Int = 0,
)

data class LookmaxDayBar(
    val date: String,
    val pct: Int,
    val isToday: Boolean,
)

/** Pure JVM scoring, ISO-week completion and streak logic for Care & Look (`lookmax`). */
object LookmaxEngine {
    fun mondayOf(isoDate: String): String = runCatching {
        LocalDate.parse(isoDate).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString()
    }.getOrDefault(isoDate)

    fun isItemDoneOn(
        item: JSONObject,
        logs: List<LocalStore.Entry>,
        date: String,
    ): Boolean {
        val id = item.optString("id")
        if (id.isBlank()) return false
        return if (item.optString("period") == "weekly") {
            val monday = mondayOf(date)
            logs.any { it.ownerId == id && it.status == "done" && it.date >= monday && it.date <= date }
        } else {
            logs.any { it.ownerId == id && it.status == "done" && it.date == date }
        }
    }

    fun weeklyDoneDate(item: JSONObject, logs: List<LocalStore.Entry>, date: String): String? {
        val id = item.optString("id")
        if (id.isBlank()) return null
        val monday = mondayOf(date)
        return logs.filter { it.ownerId == id && it.status == "done" && it.date >= monday && it.date <= date }
            .maxOfOrNull { it.date }
    }

    fun itemStreak(itemId: String, logs: List<LocalStore.Entry>, today: LocalDate = LocalDate.now()): Int {
        val doneDates = logs.filter { it.ownerId == itemId && it.status == "done" }
            .mapTo(hashSetOf()) { it.date }
        var cursor = if (today.toString() in doneDates) today else today.minusDays(1)
        var count = 0
        while (count < 365 && cursor.toString() in doneDates) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    fun summary(
        snapshot: AppSnapshot,
        date: String = LocalDate.now().toString(),
        computeStreak: Boolean = true,
    ): LookmaxSummary {
        val activeItems = snapshot.lookmaxItems.filter { it.optBoolean("active", true) }
        val amItems = activeItems.filter { it.optString("period") == "am" }
        val pmItems = activeItems.filter { it.optString("period") == "pm" }
        val weeklyItems = activeItems.filter { it.optString("period") == "weekly" }

        val amDone = amItems.count { isItemDoneOn(it, snapshot.logs, date) }
        val pmDone = pmItems.count { isItemDoneOn(it, snapshot.logs, date) }
        val weeklyDone = weeklyItems.count { isItemDoneOn(it, snapshot.logs, date) }

        val dailyTotal = amItems.size + pmItems.size
        val dailyDone = amDone + pmDone
        val weeklyTotal = weeklyItems.size

        val completedTodayCount = activeItems.count { item ->
            val id = item.optString("id")
            snapshot.logs.any { it.ownerId == id && it.status == "done" && it.date == date }
        }

        // Avoid penalizing morning score before the user logs their first care step of the day.
        val score = if (completedTodayCount == 0) {
            null
        } else {
            val dailyRatio = if (dailyTotal > 0) dailyDone.toDouble() / dailyTotal else null
            val weeklyRatio = if (weeklyTotal > 0) weeklyDone.toDouble() / weeklyTotal else null
            when {
                dailyRatio != null && weeklyRatio != null ->
                    (dailyRatio * 85.0 + weeklyRatio * 15.0).roundToInt().coerceIn(0, 100)
                dailyRatio != null -> (dailyRatio * 100.0).roundToInt().coerceIn(0, 100)
                weeklyRatio != null -> (weeklyRatio * 100.0).roundToInt().coerceIn(0, 100)
                else -> null
            }
        }

        val streak = if (computeStreak && activeItems.isNotEmpty()) {
            val todayDate = runCatching { LocalDate.parse(date) }.getOrDefault(LocalDate.now())
            val activeIds = activeItems.mapTo(hashSetOf()) { it.optString("id") }
            val activeDays = snapshot.logs
                .filter { it.ownerId in activeIds && it.status == "done" }
                .mapTo(hashSetOf()) { it.date }
            var cursor = if (date in activeDays) todayDate else todayDate.minusDays(1)
            var s = 0
            while (s < 365 && cursor.toString() in activeDays) {
                s++
                cursor = cursor.minusDays(1)
            }
            s
        } else 0

        return LookmaxSummary(
            amDone = amDone,
            amTotal = amItems.size,
            pmDone = pmDone,
            pmTotal = pmItems.size,
            weeklyDone = weeklyDone,
            weeklyTotal = weeklyTotal,
            dailyDone = dailyDone,
            dailyTotal = dailyTotal,
            completedTodayCount = completedTodayCount,
            score = score,
            streak = streak,
        )
    }

    fun lastSevenDays(
        snapshot: AppSnapshot,
        endDate: LocalDate = LocalDate.now(),
    ): List<LookmaxDayBar> {
        val dailyItems = snapshot.lookmaxItems.filter {
            it.optBoolean("active", true) && it.optString("period") != "weekly"
        }
        return (6 downTo 0).map { offset ->
            val d = endDate.minusDays(offset.toLong())
            val iso = d.toString()
            val pct = if (dailyItems.isEmpty()) 0 else {
                val done = dailyItems.count { isItemDoneOn(it, snapshot.logs, iso) }
                (done * 100.0 / dailyItems.size).roundToInt().coerceIn(0, 100)
            }
            LookmaxDayBar(date = iso, pct = pct, isToday = offset == 0)
        }
    }

    fun categoryAdherence7d(
        snapshot: AppSnapshot,
        endDate: LocalDate = LocalDate.now(),
    ): List<Pair<String, Float>> {
        val activeItems = snapshot.lookmaxItems.filter { it.optBoolean("active", true) }
        val grouped = activeItems.groupBy { it.optString("category").ifBlank { "grooming" } }
        val weekDates = (6 downTo 0).map { endDate.minusDays(it.toLong()).toString() }
        return grouped.entries.map { (cat, items) ->
            val ratio = if (items.isEmpty()) 0f else {
                val daily = items.filter { it.optString("period") != "weekly" }
                val weekly = items.filter { it.optString("period") == "weekly" }
                var possible = 0
                var hit = 0
                if (daily.isNotEmpty()) {
                    possible += daily.size * 7
                    weekDates.forEach { iso -> hit += daily.count { isItemDoneOn(it, snapshot.logs, iso) } }
                }
                if (weekly.isNotEmpty()) {
                    possible += weekly.size
                    val endIso = endDate.toString()
                    hit += weekly.count { isItemDoneOn(it, snapshot.logs, endIso) }
                }
                if (possible == 0) 0f else (hit.toFloat() / possible).coerceIn(0f, 1f)
            }
            cat to ratio
        }.sortedByDescending { it.second }
    }
}

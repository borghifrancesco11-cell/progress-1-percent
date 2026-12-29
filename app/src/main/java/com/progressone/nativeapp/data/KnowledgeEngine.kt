package com.progressone.nativeapp.data

import com.progressone.nativeapp.ui.AppSnapshot
import org.json.JSONObject
import java.time.LocalDate
import kotlin.math.roundToInt

data class KnowledgeProgressRecord(
    val lessonId: String,
    val date: String,
    val completed: Boolean,
    val quizScore: Int,
    val quizTotal: Int,
    val bookmarked: Boolean,
    val note: String
)

data class KnowledgeSummary(
    val completedCount: Int,
    val totalCount: Int,
    val streakDays: Int,
    val averageQuizAccuracyPct: Int?,
    val todayCompletedCount: Int,
    val todayBestScorePct: Int?,
    val disciplineMastery: Map<KnowledgeDiscipline, Pair<Int, Int>>,
    val bookmarkedIds: Set<String>
)

/** Deterministic rotation, progress aggregation, scoring, and persistence for Daily Knowledge. */
object KnowledgeEngine {
    fun todayLesson(
        date: LocalDate = LocalDate.now(),
        catalog: List<KnowledgeLesson> = KnowledgeCatalog.all
    ): KnowledgeLesson {
        require(catalog.isNotEmpty()) { "Knowledge catalog must not be empty" }
        val idx = Math.floorMod(date.toEpochDay().toInt(), catalog.size)
        return catalog[idx]
    }

    fun progressByLessonId(records: List<JSONObject>): Map<String, KnowledgeProgressRecord> {
        val result = linkedMapOf<String, KnowledgeProgressRecord>()
        for (obj in records) {
            val id = obj.optString("id").trim()
            if (id.isBlank()) continue
            result[id] = KnowledgeProgressRecord(
                lessonId = id,
                date = obj.optString("date").trim(),
                completed = obj.optBoolean("completed", false),
                quizScore = obj.optInt("quizScore", 0).coerceIn(0, 10),
                quizTotal = obj.optInt("quizTotal", 3).coerceIn(0, 10),
                bookmarked = obj.optBoolean("bookmarked", false),
                note = obj.optString("note").trim()
            )
        }
        return result
    }

    fun summary(
        snapshot: AppSnapshot,
        date: String = LocalDate.now().toString(),
        catalog: List<KnowledgeLesson> = KnowledgeCatalog.all
    ): KnowledgeSummary {
        val progress = progressByLessonId(snapshot.knowledgeProgress)
        val completedRecords = catalog.mapNotNull { lesson ->
            progress[lesson.id]?.takeIf { it.completed }
        }
        val completedDates = completedRecords
            .mapNotNull { rec -> runCatching { LocalDate.parse(rec.date) }.getOrNull() }
            .toSet()
        val today = runCatching { LocalDate.parse(date) }.getOrNull() ?: LocalDate.now()
        var cursor = if (today in completedDates) today else today.minusDays(1)
        var streak = 0
        while (cursor in completedDates && streak < 730) {
            streak++
            cursor = cursor.minusDays(1)
        }

        val scored = completedRecords.filter { it.quizTotal > 0 }
        val avgAccuracy = if (scored.isNotEmpty()) {
            scored.map { (it.quizScore * 100.0) / it.quizTotal }.average().roundToInt().coerceIn(0, 100)
        } else null

        val completedToday = completedRecords.filter { it.date == date }
        val todayBestPct = dailyScoreForRecords(snapshot.knowledgeProgress, date)

        val mastery = linkedMapOf<KnowledgeDiscipline, Pair<Int, Int>>()
        for (discipline in KnowledgeDiscipline.entries) {
            val inDiscipline = catalog.filter { it.discipline == discipline }
            val doneInDiscipline = inDiscipline.count { progress[it.id]?.completed == true }
            mastery[discipline] = doneInDiscipline to inDiscipline.size
        }

        val bookmarked = progress.values.filter { it.bookmarked }.map { it.lessonId }.toSet()
        return KnowledgeSummary(
            completedCount = completedRecords.size,
            totalCount = catalog.size,
            streakDays = streak,
            averageQuizAccuracyPct = avgAccuracy,
            todayCompletedCount = completedToday.size,
            todayBestScorePct = todayBestPct,
            disciplineMastery = mastery,
            bookmarkedIds = bookmarked
        )
    }

    /** Returns 70..100 when at least one lesson is completed on [date], or null otherwise (no morning penalty). */
    fun dailyScoreForRecords(records: List<JSONObject>, date: String): Int? {
        val doneToday = records.filter { it.optBoolean("completed") && it.optString("date") == date }
        if (doneToday.isEmpty()) return null
        return doneToday.maxOf { rec ->
            val total = rec.optInt("quizTotal", 3).coerceAtLeast(1)
            val score = rec.optInt("quizScore", 0).coerceIn(0, total)
            (70.0 + (score * 30.0 / total)).roundToInt().coerceIn(70, 100)
        }
    }

    fun saveLessonResult(
        store: LocalStore,
        lessonId: String,
        date: String,
        quizScore: Int,
        quizTotal: Int,
        bookmarked: Boolean? = null,
        note: String? = null
    ) {
        val existing = store.find("knowledge_progress", lessonId)
        val merged = existing?.let { JSONObject(it.toString()) } ?: JSONObject().put("id", lessonId)
        val prevBest = existing?.optInt("quizScore", 0) ?: 0
        val safeTotal = quizTotal.coerceIn(1, 10)
        val safeScore = quizScore.coerceIn(0, safeTotal)
        val wasCompletedToday = existing?.optBoolean("completed") == true && existing.optString("date") == date
        merged.put("completed", true)
        merged.put("date", date)
        merged.put("quizTotal", safeTotal)
        merged.put("quizScore", if (wasCompletedToday) maxOf(prevBest, safeScore) else maxOf(prevBest, safeScore))
        if (bookmarked != null) merged.put("bookmarked", bookmarked)
        else if (!merged.has("bookmarked")) merged.put("bookmarked", false)
        if (note != null) merged.put("note", note.trim().take(500))
        store.put("knowledge_progress", merged)
    }

    fun saveNote(store: LocalStore, lessonId: String, note: String) {
        val existing = store.find("knowledge_progress", lessonId)
        val merged = existing?.let { JSONObject(it.toString()) } ?: JSONObject().put("id", lessonId)
        val date = merged.optString("date").trim()
        if (date.isBlank()) merged.remove("date")
        merged.put("note", note.trim().take(500))
        store.put("knowledge_progress", merged)
    }

    fun toggleBookmark(store: LocalStore, lessonId: String) {
        val existing = store.find("knowledge_progress", lessonId)
        val merged = existing?.let { JSONObject(it.toString()) } ?: JSONObject().put("id", lessonId)
        val date = merged.optString("date").trim()
        if (date.isBlank()) merged.remove("date")
        val next = !(existing?.optBoolean("bookmarked", false) ?: false)
        merged.put("bookmarked", next)
        store.put("knowledge_progress", merged)
    }
}

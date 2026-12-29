package com.progressone.nativeapp.data

import com.progressone.nativeapp.ui.AppSnapshot
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class KnowledgeEngineTest {
    @Test
    fun catalogHas35ValidBilingualLessonsAcross7Disciplines() {
        val all = KnowledgeCatalog.all
        assertEquals(35, all.size)
        val ids = all.map { it.id }.toSet()
        assertEquals("Lesson IDs must be unique", 35, ids.size)

        KnowledgeDiscipline.entries.forEach { discipline ->
            val count = all.count { it.discipline == discipline }
            assertEquals("Discipline $discipline must have 5 lessons", 5, count)
        }

        for (lesson in all) {
            assertTrue("${lesson.id}: readMinutes", lesson.readMinutes in 3..5)
            assertTrue("${lesson.id}: title EN", lesson.title.en.isNotBlank())
            assertTrue("${lesson.id}: title IT", lesson.title.it.isNotBlank())
            assertTrue("${lesson.id}: hook EN", lesson.hook.en.isNotBlank())
            assertTrue("${lesson.id}: hook IT", lesson.hook.it.isNotBlank())
            assertEquals("${lesson.id}: must have 3 cards", 3, lesson.cards.size)
            lesson.cards.forEachIndexed { idx, card ->
                assertTrue("${lesson.id} card $idx heading EN", card.heading.en.isNotBlank())
                assertTrue("${lesson.id} card $idx heading IT", card.heading.it.isNotBlank())
                assertTrue("${lesson.id} card $idx body EN", card.body.en.isNotBlank())
                assertTrue("${lesson.id} card $idx body IT", card.body.it.isNotBlank())
            }
            assertTrue("${lesson.id}: connection EN", lesson.connection.en.isNotBlank())
            assertTrue("${lesson.id}: connection IT", lesson.connection.it.isNotBlank())
            assertTrue("${lesson.id}: relatedLessonId '${lesson.relatedLessonId}' must exist", lesson.relatedLessonId in ids)
            assertNotEquals("${lesson.id}: relatedLessonId must not self-reference", lesson.id, lesson.relatedLessonId)
            assertTrue("${lesson.id}: quoteText EN", lesson.quoteText.en.isNotBlank())
            assertTrue("${lesson.id}: quoteText IT", lesson.quoteText.it.isNotBlank())
            assertTrue("${lesson.id}: quoteAuthor", lesson.quoteAuthor.isNotBlank())
            assertEquals("${lesson.id}: must have 3 quiz questions", 3, lesson.quiz.size)
            lesson.quiz.forEachIndexed { qi, q ->
                assertTrue("${lesson.id} q$qi prompt EN", q.prompt.en.isNotBlank())
                assertTrue("${lesson.id} q$qi prompt IT", q.prompt.it.isNotBlank())
                assertEquals("${lesson.id} q$qi must have 3 options", 3, q.options.size)
                assertTrue("${lesson.id} q$qi correctIndex out of bounds", q.correctIndex in 0..2)
                q.options.forEachIndexed { oi, opt ->
                    assertTrue("${lesson.id} q$qi opt$oi EN", opt.en.isNotBlank())
                    assertTrue("${lesson.id} q$qi opt$oi IT", opt.it.isNotBlank())
                }
                assertTrue("${lesson.id} q$qi explanation EN", q.explanation.en.isNotBlank())
                assertTrue("${lesson.id} q$qi explanation IT", q.explanation.it.isNotBlank())
            }
        }
    }

    @Test
    fun todayLessonSelectionIsDeterministic() {
        val d1 = LocalDate.of(2026, 12, 29)
        val first = KnowledgeEngine.todayLesson(d1)
        val second = KnowledgeEngine.todayLesson(d1)
        assertEquals(first.id, second.id)
        assertNotNull(KnowledgeCatalog.byId(first.id))
    }

    @Test
    fun streakAndDailyScoreBehaveWithoutMorningPenalty() {
        val emptySnap = AppSnapshot(
            trackers = emptyList(), tasks = emptyList(), challenges = emptyList(),
            garments = emptyList(), outfits = emptyList(), wears = emptyList(),
            subjects = emptyList(), grades = emptyList(), exams = emptyList(),
            transactions = emptyList(), packing = emptyList(), wishlist = emptyList(),
            foods = emptyList(), sleeps = emptyList(), gymTemplates = emptyList(),
            gymWorkouts = emptyList(), logs = emptyList(), goalGrade = 7.0, monthBudget = 0.0
        )
        assertNull(DailyProgressEngine.today(emptySnap, setOf("knowledge"), date = "2026-12-29").moduleScores["knowledge"])
        assertEquals(0, KnowledgeEngine.summary(emptySnap, "2026-12-29").streakDays)

        val recs = listOf(
            JSONObject().put("id", "phil_control").put("completed", true).put("date", "2026-12-29").put("quizScore", 3).put("quizTotal", 3),
            JSONObject().put("id", "hist_printing").put("completed", true).put("date", "2026-12-28").put("quizScore", 2).put("quizTotal", 3),
            JSONObject().put("id", "sci_entropy").put("completed", false).put("bookmarked", true)
        )
        val snap = emptySnap.copy(knowledgeProgress = recs)
        val sum = KnowledgeEngine.summary(snap, "2026-12-29")
        assertEquals(2, sum.completedCount)
        assertEquals(2, sum.streakDays)
        assertEquals(setOf("sci_entropy"), sum.bookmarkedIds)
        assertEquals(100, KnowledgeEngine.dailyScoreForRecords(recs, "2026-12-29"))
        assertEquals(90, KnowledgeEngine.dailyScoreForRecords(recs, "2026-12-28"))

        val breakdown = DailyProgressEngine.today(snap, setOf("knowledge"), date = "2026-12-29")
        assertEquals(100, breakdown.moduleScores["knowledge"])
        assertEquals(1, breakdown.completedActions)
    }
}

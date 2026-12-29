package com.progressone.nativeapp.data

/** Disciplines covered by the offline Daily Knowledge Studio. */
enum class KnowledgeDiscipline(val id: String, val labelEn: String, val labelIt: String) {
    PHILOSOPHY("philosophy", "Philosophy", "Filosofia"),
    HISTORY("history", "History", "Storia"),
    SCIENCE("science", "Science", "Scienza"),
    ECONOMICS("economics", "Economics", "Economia"),
    GEOPOLITICS("geopolitics", "Geopolitics", "Geopolitica"),
    PSYCHOLOGY("psychology", "Psychology", "Psicologia"),
    LITERATURE("literature", "Literature & Art", "Letteratura e Arte");

    fun label(lang: String): String = if (lang == "it") labelIt else labelEn
}

data class BilingualText(val en: String, val it: String) {
    fun resolve(lang: String): String = if (lang == "it") it else en
}

data class LessonCard(
    val heading: BilingualText,
    val body: BilingualText
)

data class QuizQuestion(
    val prompt: BilingualText,
    val options: List<BilingualText>,
    val correctIndex: Int,
    val explanation: BilingualText
)

data class KnowledgeLesson(
    val id: String,
    val discipline: KnowledgeDiscipline,
    val readMinutes: Int,
    val title: BilingualText,
    val hook: BilingualText,
    val cards: List<LessonCard>,
    val connection: BilingualText,
    val relatedLessonId: String,
    val quoteText: BilingualText,
    val quoteAuthor: String,
    val quiz: List<QuizQuestion>
)

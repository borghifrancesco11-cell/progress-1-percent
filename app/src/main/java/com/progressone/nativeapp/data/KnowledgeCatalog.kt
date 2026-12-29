package com.progressone.nativeapp.data

/** Unified offline catalog of 35 bilingual micro-lessons across 7 disciplines. */
object KnowledgeCatalog {
    val all: List<KnowledgeLesson> by lazy {
        KnowledgeCatalogPart1.lessons + KnowledgeCatalogPart2.lessons
    }

    private val byIdMap: Map<String, KnowledgeLesson> by lazy {
        all.associateBy { it.id }
    }

    fun byId(id: String): KnowledgeLesson? = byIdMap[id]
}

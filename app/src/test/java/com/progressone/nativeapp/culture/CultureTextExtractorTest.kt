package com.progressone.nativeapp.culture

import org.junit.Assert.*
import org.junit.Test

class CultureTextExtractorTest {
    @Test fun cleansHyphenatedBreaksAndWhitespace() {
        val cleaned = CultureTextExtractor.cleanExtractedText("pro-\ngresso   quotidiano\n  costante")
        assertEquals("progresso quotidiano costante", cleaned)
    }

    @Test fun splitsLongTextOnSentenceBoundaries() {
        val sentence = "This is a clear sentence for reading aloud. "
        val text = sentence.repeat(30)
        val chunks = CultureTextExtractor.splitForTts(text, maxChunkChars = 400)
        assertTrue(chunks.size >= 3)
        assertTrue(chunks.all { it.length <= 400 })
        assertTrue(chunks.first().endsWith("."))
    }

    @Test fun handlesBlankText() {
        assertTrue(CultureTextExtractor.splitForTts("   \n  ").isEmpty())
    }
}

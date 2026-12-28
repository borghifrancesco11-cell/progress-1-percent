package com.progressone.nativeapp.culture

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class ExtractedPage(
    val pageIndex: Int,
    val totalPages: Int,
    val text: String
)

/** Extracts PDF page text (API 35+ native text when available, ML Kit OCR fallback for minSdk 26+). */
object CultureTextExtractor {
    private val hyphenBreak = Regex("""([A-Za-zÀ-ÿ])-\s*\n\s*([A-Za-zÀ-ÿ])""")
    private val multiSpace = Regex("""[ \t\r\n]+""")

    /** Pure JVM cleaner that rejoins hyphenated line breaks and collapses whitespace. */
    fun cleanExtractedText(raw: String): String {
        if (raw.isBlank()) return ""
        return raw
            .replace(hyphenBreak, "$1$2")
            .replace(multiSpace, " ")
            .trim()
    }

    /** Pure JVM chunker respecting Android TextToSpeech max input length (~4000 chars). */
    fun splitForTts(text: String, maxChunkChars: Int = 3200): List<String> {
        val cleaned = cleanExtractedText(text)
        if (cleaned.isEmpty()) return emptyList()
        val limit = maxChunkChars.coerceAtLeast(200)
        if (cleaned.length <= limit) return listOf(cleaned)

        val chunks = mutableListOf<String>()
        var start = 0
        while (start < cleaned.length) {
            val end = (start + limit).coerceAtMost(cleaned.length)
            if (end == cleaned.length) {
                chunks += cleaned.substring(start).trim()
                break
            }
            val sentenceBreak = maxOf(
                cleaned.lastIndexOf(". ", end),
                cleaned.lastIndexOf("! ", end),
                cleaned.lastIndexOf("? ", end),
                cleaned.lastIndexOf("; ", end),
            )
            val cut = when {
                sentenceBreak > start + limit / 2 -> sentenceBreak + 1
                else -> cleaned.lastIndexOf(' ', end).takeIf { it > start } ?: end
            }
            val piece = cleaned.substring(start, cut).trim()
            if (piece.isNotEmpty()) chunks += piece
            start = cut
            while (start < cleaned.length && cleaned[start] == ' ') start++
        }
        return chunks
    }

    suspend fun pageCount(context: Context, uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val pfd = context.contentResolver.openFileDescriptor(uri, "r")
                ?: error("Cannot open PDF file")
            pfd.use { fd ->
                PdfRenderer(fd).use { renderer -> renderer.pageCount }
            }
        }
    }

    suspend fun extractPageText(context: Context, uri: Uri, pageIndex: Int): Result<ExtractedPage> =
        withContext(Dispatchers.IO) {
            runCatching {
                val pfd = context.contentResolver.openFileDescriptor(uri, "r")
                    ?: error("Cannot open PDF file")
                pfd.use { fd ->
                    PdfRenderer(fd).use { renderer ->
                        val total = renderer.pageCount
                        require(total > 0) { "PDF has no pages" }
                        val safeIndex = pageIndex.coerceIn(0, total - 1)
                        renderer.openPage(safeIndex).use { page ->
                            val nativeText = if (Build.VERSION.SDK_INT >= 35) {
                                runCatching {
                                    page.getTextContents().joinToString("\n") { it.text }
                                }.getOrDefault("")
                            } else ""

                            val text = if (nativeText.isNotBlank()) {
                                cleanExtractedText(nativeText)
                            } else {
                                ocrPage(page)
                            }
                            ExtractedPage(pageIndex = safeIndex, totalPages = total, text = text)
                        }
                    }
                }
            }
        }

    private suspend fun ocrPage(page: PdfRenderer.Page): String {
        val targetWidth = (page.width * 2).coerceIn(600, 1600)
        val scale = targetWidth.toFloat() / page.width.coerceAtLeast(1)
        val targetHeight = (page.height * scale).toInt().coerceIn(400, 2200)
        val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        try {
            Canvas(bitmap).drawColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            try {
                val result = recognizer.process(InputImage.fromBitmap(bitmap, 0)).await()
                return cleanExtractedText(result.text)
            } finally {
                runCatching { recognizer.close() }
            }
        } finally {
            bitmap.recycle()
        }
    }
}

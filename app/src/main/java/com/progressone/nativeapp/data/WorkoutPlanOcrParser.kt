package com.progressone.nativeapp.data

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
import java.time.LocalDate

/**
 * Offline parser turning PDF workout sheets (API 35+ native text or ML Kit OCR)
 * and printed gym sheet photos into an editable, applicable [WorkoutPlan].
 */
object WorkoutPlanOcrParser {
    private val dayHeadingRegex = Regex(
        """^(?:day|giorno|scheda|workout|sessione|luned[iì]|marted[iì]|mercoled[iì]|gioved[iì]|venerd[iì]|sabato|domenica|monday|tuesday|wednesday|thursday|friday|saturday|sunday|push|pull|legs|upper|lower|full\s*body)\b.*$""",
        RegexOption.IGNORE_CASE,
    )
    private val exerciseLineRegex = Regex(
        """^[-*•\d.)\s]*([A-Za-zÀ-ÿ][A-Za-zÀ-ÿ0-9\s/()'-]{2,70}?)\s*(?:[-–:|]\s*)?(\d{1,2})\s*[x×X]\s*(\d{1,3}(?:\s*[-–]\s*\d{1,3})?|max|amrap)(.*)$""",
        RegexOption.IGNORE_CASE,
    )
    private val setsRepsOnlyRegex = Regex(
        """^(\d{1,2})\s*(?:[x×X]|serie\s*[x×X]?|sets?\s*[x×X]?)\s*(\d{1,3}(?:\s*[-–]\s*\d{1,3})?|max|amrap)(.*)$""",
        RegexOption.IGNORE_CASE,
    )
    private val tableHeaderNoiseRegex = Regex(
        """^(?:esercizio|exercise|serie|sets?|rip(?:etizioni)?|reps?|rec(?:upero)?|rest|note|notes|peso|load|carico|kg)(?:\s*[/|,]\s*(?:esercizio|exercise|serie|sets?|rip(?:etizioni)?|reps?|rec(?:upero)?|rest|note|notes|peso|load|carico|kg))*$""",
        RegexOption.IGNORE_CASE,
    )
    private val minSecRestRegex = Regex("""(\d)\s*['′]\s*(\d{2})\s*["″]?""")
    private val quoteSecRestRegex = Regex("""(\d{2,3})\s*["″]""")
    private val restRegex = Regex("""(?:rec(?:upero)?|rest|pausa)?\s*[:(]?\s*(\d{2,3})\s*(?:s|sec|secondi|seconds)?\b""", RegexOption.IGNORE_CASE)
    private val minRestRegex = Regex("""(?:rec(?:upero)?|rest|pausa)\s*[:(]?\s*(\d)\s*(?:'|min|m)\b""", RegexOption.IGNORE_CASE)
    private val trailingSetNoise = Regex("""\s+(?:serie|sets?)\s*$""", RegexOption.IGNORE_CASE)
    private val leadingBulletNoise = Regex("""^[-*•\d.)\s]+""")

    fun parse(
        rawText: String,
        defaultName: String = "Imported Plan",
        todayIso: String = LocalDate.now().toString(),
        source: String = "ocr",
    ): WorkoutPlan? {
        if (rawText.isBlank()) return null
        val lines = rawText.lines().map { it.trim() }.filter { it.length >= 3 }
        if (lines.isEmpty()) return null

        val days = mutableListOf<Pair<String, MutableList<WorkoutPlanExercise>>>()
        var currentTitle = "Day 1"
        var currentExercises = mutableListOf<WorkoutPlanExercise>()

        fun flushDay() {
            if (currentExercises.isNotEmpty()) {
                days += currentTitle.take(100) to currentExercises.toMutableList()
                currentExercises = mutableListOf()
            }
        }

        var idx = 0
        while (idx < lines.size) {
            val line = lines[idx]
            val match = exerciseLineRegex.find(line)
            if (match != null) {
                val rawName = match.groupValues[1].replace(trailingSetNoise, "").trim().trimEnd('-', ':', '–')
                val sets = match.groupValues[2].toIntOrNull()
                val reps = match.groupValues[3].replace(" ", "").replace('–', '-')
                val tail = match.groupValues[4]
                if (rawName.length >= 3 && sets != null && sets in 1..12 && reps.isNotBlank()) {
                    val restSec = parseRestSeconds(tail) ?: 90
                    currentExercises += WorkoutPlanExercise(
                        name = rawName.take(120),
                        sets = sets,
                        reps = reps.take(32),
                        restSec = restSec.coerceIn(15, 600),
                    )
                    idx++
                    continue
                }
            }

            if (dayHeadingRegex.matches(line) && !line.contains(Regex("""\d\s*[x×X]\s*\d"""))) {
                flushDay()
                currentTitle = line.take(100)
                idx++
                continue
            }

            // Support 2-line / tabular PDF workout sheets (exercise name on one line, sets x reps on the next)
            val nextLine = lines.getOrNull(idx + 1)
            val nextMatch = nextLine?.let { setsRepsOnlyRegex.find(it) }
            val cleanCandidate = leadingBulletNoise.replace(line, "").trim().trimEnd('-', ':', '–')
            val isTitleCandidate = cleanCandidate.length in 3..65 &&
                cleanCandidate.any { it.isLetter() } &&
                !tableHeaderNoiseRegex.matches(cleanCandidate) &&
                !dayHeadingRegex.matches(cleanCandidate)
            if (isTitleCandidate && nextMatch != null) {
                val sets = nextMatch.groupValues[1].toIntOrNull()
                val reps = nextMatch.groupValues[2].replace(" ", "").replace('–', '-')
                val tail = nextMatch.groupValues[3]
                if (sets != null && sets in 1..12 && reps.isNotBlank()) {
                    val restSec = parseRestSeconds(tail) ?: 90
                    currentExercises += WorkoutPlanExercise(
                        name = cleanCandidate.take(120),
                        sets = sets,
                        reps = reps.take(32),
                        restSec = restSec.coerceIn(15, 600),
                    )
                    idx += 2
                    continue
                }
            }
            idx++
        }
        flushDay()

        if (days.isEmpty()) return null
        val planDays = days.take(7).map { (title, exs) ->
            WorkoutPlanDay(title = title, exercises = exs.take(20))
        }
        val cleanSource = if (source in WorkoutPlanValidator.ALLOWED_SOURCES) source else "ocr"
        val noteText = if (cleanSource == "pdf") {
            "Imported from PDF — review and apply."
        } else {
            "Imported via on-device ML Kit OCR — review before saving."
        }
        return WorkoutPlan(
            name = defaultName.trim().ifBlank { "Imported Plan" }.take(120),
            goal = "imported",
            daysPerWeek = planDays.size,
            source = cleanSource,
            createdDate = todayIso,
            notes = noteText,
            days = planDays,
        )
    }

    private fun parseRestSeconds(tail: String): Int? {
        if (tail.isBlank()) return null
        minSecRestRegex.find(tail)?.let { m ->
            val mins = m.groupValues[1].toIntOrNull() ?: return@let
            val secs = m.groupValues[2].toIntOrNull() ?: return@let
            val total = mins * 60 + secs
            if (total in 15..600) return total
        }
        quoteSecRestRegex.find(tail)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { secs ->
            if (secs in 15..600) return secs
        }
        minRestRegex.find(tail)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { mins ->
            if (mins in 1..5) return mins * 60
        }
        restRegex.find(tail)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { secs ->
            if (secs in 15..600) return secs
        }
        return null
    }

    suspend fun extractFromBitmap(bitmap: Bitmap): Result<WorkoutPlan?> = runCatching {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val result = recognizer.process(image).await()
            parse(result.text, source = "ocr")
        } finally {
            runCatching { recognizer.close() }
        }
    }

    suspend fun extractFromPdf(
        context: Context,
        uri: Uri,
        displayName: String? = null,
    ): Result<WorkoutPlan?> = withContext(Dispatchers.IO) {
        runCatching {
            val pfd = context.contentResolver.openFileDescriptor(uri, "r")
                ?: error("Cannot open PDF file.")
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            try {
                pfd.use { fd ->
                    PdfRenderer(fd).use { renderer ->
                        val pageLimit = minOf(renderer.pageCount, 12)
                        require(pageLimit > 0) { "PDF has no pages." }
                        val combined = StringBuilder()
                        for (index in 0 until pageLimit) {
                            renderer.openPage(index).use { page ->
                                val nativeText = if (Build.VERSION.SDK_INT >= 35) {
                                    runCatching {
                                        page.getTextContents().joinToString("\n") { it.text }
                                    }.getOrDefault("")
                                } else ""
                                val pageText = if (nativeText.isNotBlank()) {
                                    nativeText
                                } else {
                                    ocrPdfPage(page, recognizer)
                                }
                                if (pageText.isNotBlank()) {
                                    if (combined.isNotEmpty()) combined.append('\n')
                                    combined.append(pageText)
                                }
                            }
                        }
                        val cleanName = displayName
                            ?.substringBeforeLast('.')
                            ?.replace('_', ' ')
                            ?.trim()
                            ?.takeIf { it.isNotBlank() }
                            ?: "PDF Plan"
                        parse(combined.toString(), defaultName = cleanName, source = "pdf")
                    }
                }
            } finally {
                runCatching { recognizer.close() }
            }
        }
    }

    private suspend fun ocrPdfPage(
        page: PdfRenderer.Page,
        recognizer: com.google.mlkit.vision.text.TextRecognizer,
    ): String {
        val targetWidth = (page.width * 2).coerceIn(720, 1500)
        val scale = targetWidth.toFloat() / page.width.coerceAtLeast(1)
        val targetHeight = (page.height * scale).toInt().coerceIn(500, 2200)
        val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        return try {
            Canvas(bitmap).drawColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            recognizer.process(InputImage.fromBitmap(bitmap, 0)).await().text
        } finally {
            bitmap.recycle()
        }
    }
}

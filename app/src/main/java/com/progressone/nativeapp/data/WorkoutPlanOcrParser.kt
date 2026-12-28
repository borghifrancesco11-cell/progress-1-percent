package com.progressone.nativeapp.data

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

/**
 * Offline parser turning printed gym workout sheets (ML Kit OCR output)
 * into an editable [WorkoutPlan].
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
    private val restRegex = Regex("""(?:rec(?:upero)?|rest|pausa)?\s*[:(]?\s*(\d{2,3})\s*(?:s|sec|secondi|seconds)?\b""", RegexOption.IGNORE_CASE)
    private val minRestRegex = Regex("""(?:rec(?:upero)?|rest|pausa)\s*[:(]?\s*(\d)\s*(?:'|min|m)\b""", RegexOption.IGNORE_CASE)
    private val trailingSetNoise = Regex("""\s+(?:serie|sets?)\s*$""", RegexOption.IGNORE_CASE)

    fun parse(
        rawText: String,
        defaultName: String = "Imported Plan",
        todayIso: String = LocalDate.now().toString(),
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

        for (line in lines) {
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
                    continue
                }
            }
            if (dayHeadingRegex.matches(line) && !line.contains(Regex("""\d\s*[x×X]\s*\d"""))) {
                flushDay()
                currentTitle = line.take(100)
            }
        }
        flushDay()

        if (days.isEmpty()) return null
        val planDays = days.take(7).map { (title, exs) ->
            WorkoutPlanDay(title = title, exercises = exs.take(20))
        }
        return WorkoutPlan(
            name = defaultName.trim().ifBlank { "Imported Plan" }.take(120),
            goal = "imported",
            daysPerWeek = planDays.size,
            source = "ocr",
            createdDate = todayIso,
            notes = "Imported via on-device ML Kit OCR — review before saving.",
            days = planDays,
        )
    }

    private fun parseRestSeconds(tail: String): Int? {
        if (tail.isBlank()) return null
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
            parse(result.text)
        } finally {
            runCatching { recognizer.close() }
        }
    }
}

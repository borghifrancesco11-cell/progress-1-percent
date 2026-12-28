package com.progressone.nativeapp.data

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import java.util.Locale
import kotlin.math.roundToInt

/** Extracted cardio/machine display metrics from a gym workout photo. */
data class WorkoutOcrMetrics(
    val durationMinutes: Int? = null,
    val distanceKm: Double? = null,
    val caloriesKcal: Int? = null,
    val summaryNote: String = ""
) {
    val hasAny: Boolean get() = durationMinutes != null || distanceKm != null || caloriesKcal != null
}

object GymWorkoutOcr {
    private val hmsRegex = Regex("""\b(\d{1,2}):([0-5]\d):([0-5]\d)\b""")
    private val msRegex = Regex("""\b(\d{1,3}):([0-5]\d)\b""")
    private val minRegex = Regex("""\b(\d{1,3})\s*(?:min(?:s|uti|utes)?)\b""", RegexOption.IGNORE_CASE)
    private val kmRegex = Regex("""\b(\d{1,3}(?:[.,]\d{1,2})?)\s*km\b""", RegexOption.IGNORE_CASE)
    private val miRegex = Regex("""\b(\d{1,2}(?:[.,]\d{1,2})?)\s*(?:mi(?:les?)?)\b""", RegexOption.IGNORE_CASE)
    private val kcalRegex = Regex("""\b(\d{2,5})\s*(?:k?cal(?:ories?|orie)?)\b""", RegexOption.IGNORE_CASE)

    /** Pure JVM parser for treadmill, bike, elliptical, and rower display text. */
    fun parse(rawText: String): WorkoutOcrMetrics {
        if (rawText.isBlank()) return WorkoutOcrMetrics()
        val text = rawText.replace('\n', ' ')

        val durationMinutes = hmsRegex.find(text)?.let { match ->
            val hours = match.groupValues[1].toIntOrNull() ?: 0
            val minutes = match.groupValues[2].toIntOrNull() ?: 0
            val seconds = match.groupValues[3].toIntOrNull() ?: 0
            (hours * 60 + minutes + if (seconds >= 30) 1 else 0).takeIf { it in 1..600 }
        } ?: minRegex.find(text)?.let { match ->
            match.groupValues[1].toIntOrNull()?.takeIf { it in 1..600 }
        } ?: msRegex.find(text)?.let { match ->
            val minutes = match.groupValues[1].toIntOrNull() ?: 0
            val seconds = match.groupValues[2].toIntOrNull() ?: 0
            (minutes + if (seconds >= 30) 1 else 0).takeIf { it in 1..600 }
        }

        val distanceKm = kmRegex.find(text)?.let { match ->
            match.groupValues[1].replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.1..300.0 }
        } ?: miRegex.find(text)?.let { match ->
            match.groupValues[1].replace(',', '.').toDoubleOrNull()
                ?.let { (it * 1.60934 * 100.0).roundToInt() / 100.0 }
                ?.takeIf { it in 0.1..300.0 }
        }

        val caloriesKcal = kcalRegex.find(text)?.let { match ->
            match.groupValues[1].toIntOrNull()?.takeIf { it in 10..10_000 }
        }

        val parts = buildList {
            if (durationMinutes != null) add("$durationMinutes min")
            if (distanceKm != null) add("%.2f km".format(Locale.US, distanceKm))
            if (caloriesKcal != null) add("$caloriesKcal kcal")
        }
        return WorkoutOcrMetrics(
            durationMinutes = durationMinutes,
            distanceKm = distanceKm,
            caloriesKcal = caloriesKcal,
            summaryNote = if (parts.isEmpty()) "" else "OCR: ${parts.joinToString(" · ")}"
        )
    }

    /** Runs on-device ML Kit Latin text recognition against [bitmap]. */
    suspend fun extractFromBitmap(bitmap: Bitmap): Result<WorkoutOcrMetrics> = runCatching {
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

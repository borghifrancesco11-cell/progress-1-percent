package com.progressone.nativeapp.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.exifinterface.media.ExifInterface
import com.progressone.nativeapp.data.LocalStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

internal suspend fun saveGymBitmap(store: LocalStore, bitmap: Bitmap): String = withContext(Dispatchers.IO) {
    val outputName = "gym_${UUID.randomUUID()}.jpg"
    store.withMediaLock {
        val file = store.photoFile(outputName) ?: error("Invalid workout photo")
        val temporary = File(store.photoDirectory, ".$outputName.${UUID.randomUUID()}.tmp")
        try {
            temporary.outputStream().use { output ->
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)) {
                    "Unable to encode workout photo"
                }
                output.fd.sync()
            }
            check(temporary.renameTo(file)) { "Unable to save workout photo" }
            outputName
        } finally {
            temporary.delete()
        }
    }
}

internal fun decodeGymUri(context: Context, uri: Uri): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sampleSize = 1
    while (maxOf(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) > 1280) sampleSize *= 2
    val decoded = resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(
            it,
            null,
            BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        )
    } ?: return null
    val orientation = resolver.openInputStream(uri)?.use { stream ->
        runCatching {
            ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    } ?: ExifInterface.ORIENTATION_NORMAL
    return orientGymBitmap(decoded, orientation)
}

internal fun decodeGymPhotoFile(file: File?, maxSide: Int): Bitmap? {
    if (file?.isFile != true) return null
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > maxSide || bounds.outHeight / sample > maxSide) sample *= 2
        val decoded = BitmapFactory.decodeFile(
            file.absolutePath,
            BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        ) ?: return null
        val orientation = runCatching {
            ExifInterface(file.absolutePath).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        orientGymBitmap(decoded, orientation)
    }.getOrNull()
}

internal fun orientGymBitmap(decoded: Bitmap, orientation: Int): Bitmap {
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(-1f, -1f)
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> {
            matrix.postRotate(90f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_TRANSPOSE -> {
            matrix.postRotate(270f)
            matrix.postScale(-1f, 1f)
        }
    }
    if (matrix.isIdentity) return decoded
    val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
    if (rotated !== decoded) decoded.recycle()
    return rotated
}

@Composable
internal fun gymPhotoAsync(file: File?, maxSide: Int): Bitmap? {
    val image by produceState<Bitmap?>(null, file?.absolutePath, file?.lastModified(), maxSide) {
        value = withContext(Dispatchers.IO) { decodeGymPhotoFile(file, maxSide) }
    }
    return image
}

internal fun parseExercises(template: JSONObject): List<GymExercise> {
    val array = template.optJSONArray("exercises") ?: return emptyList()
    return (0 until array.length()).mapNotNull { index ->
        val exercise = array.optJSONObject(index) ?: return@mapNotNull null
        val setsArray = exercise.optJSONArray("sets") ?: JSONArray()
        GymExercise(
            name = exercise.optString("name", "Exercise"),
            rest = exercise.optInt("rest", 90),
            bodyweight = exercise.optBoolean("bodyweight", false),
            sets = (0 until setsArray.length()).mapNotNull { setIndex ->
                val set = setsArray.optJSONObject(setIndex) ?: return@mapNotNull null
                GymSet(set.optInt("reps", 10), set.optDouble("weight", 0.0), false)
            }
        )
    }
}

internal fun countSets(template: JSONObject): Int {
    val array = template.optJSONArray("exercises") ?: return 0
    var total = 0
    for (i in 0 until array.length()) {
        total += array.optJSONObject(i)?.optJSONArray("sets")?.length() ?: 0
    }
    return total
}

internal fun workoutVolume(workout: JSONObject): Double {
    val array = workout.optJSONArray("exercises") ?: return 0.0
    var total = 0.0
    for (i in 0 until array.length()) {
        val sets = array.optJSONObject(i)?.optJSONArray("sets") ?: continue
        for (j in 0 until sets.length()) {
            val set = sets.optJSONObject(j) ?: continue
            if (set.optBoolean("done")) total += set.optInt("reps") * set.optDouble("weight")
        }
    }
    return total
}

internal fun personalRecords(workouts: List<JSONObject>): List<Pair<String, Double>> {
    val best = mutableMapOf<String, Double>()
    workouts.forEach { workout ->
        val array = workout.optJSONArray("exercises") ?: return@forEach
        for (i in 0 until array.length()) {
            val exercise = array.optJSONObject(i) ?: continue
            val name = exercise.optString("name")
            val sets = exercise.optJSONArray("sets") ?: continue
            for (j in 0 until sets.length()) {
                val set = sets.optJSONObject(j) ?: continue
                if (!set.optBoolean("done")) continue
                val weight = set.optDouble("weight", 0.0)
                if (name.isNotBlank() && weight > (best[name] ?: 0.0)) best[name] = weight
            }
        }
    }
    return best.entries.sortedByDescending { it.value }.take(6).map { it.key to it.value }
}

internal fun formatWorkoutDate(iso: String): String = try {
    LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH))
} catch (_: Exception) {
    iso
}

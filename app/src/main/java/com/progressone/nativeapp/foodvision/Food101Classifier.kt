package com.progressone.nativeapp.foodvision

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.Closeable
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.FloatBuffer
import java.security.MessageDigest
import kotlin.math.exp

/**
 * On-device Food-101 image classifier using the official Swin Transformer Q4 ONNX model.
 * Model size: ~58 MB (4-bit block MatMulNBits quantization, FP32 patch conv — zero ConvInteger issues).
 *
 * Input: "pixel_values" [1, 3, 224, 224] RGB, normalized with ImageNet mean/std.
 * Output: "logits" [1, 101] float logits.
 *
 * Bundled inside the APK so food photo recognition works 100% offline out of the box,
 * while keeping the APK ~4x smaller than the old 352 MB FP32 model.
 */
class Food101Classifier private constructor(context: Context) : Closeable {
    data class Prediction(val label: String, val confidence: Float)
    class ModelNotDownloadedException(
        message: String = "Food Vision AI model (~58 MB) is not installed yet. Tap Download in Food to install it."
    ) : IllegalStateException(message)

    private val environment = OrtEnvironment.getEnvironment()
    private val options = OrtSession.SessionOptions().apply {
        setIntraOpNumThreads(2)
    }
    private val session: OrtSession
    private val inputName: String
    private val labels: List<String>

    init {
        try {
            labels = context.assets.open(LABELS_FILE)
                .bufferedReader(Charsets.UTF_8).use { it.readLines() }
                .filter { it.isNotBlank() }
            require(labels.size == 101) { "Expected 101 Food-101 English labels, found ${labels.size}" }

            // Create session via file path to utilize memory-mapped file access
            val modelFile = materializeModel(context)
            session = environment.createSession(modelFile.absolutePath, options)
            inputName = session.inputNames.firstOrNull()
                ?: error("Food-101 model has no input tensor")
        } catch (t: Throwable) {
            runCatching { options.close() }
            throw t
        }
    }

    fun classify(bitmap: Bitmap, topK: Int = 4): List<Prediction> {
        require(topK in 1..101)
        val inputFloats = imageToNchwFloat32(bitmap)
        val shape = longArrayOf(1, 3, 224, 224)
        OnnxTensor.createTensor(environment, FloatBuffer.wrap(inputFloats), shape).use { input ->
            session.run(mapOf(inputName to input)).use { output ->
                @Suppress("UNCHECKED_CAST")
                val scores = (output[0].value as Array<FloatArray>)[0]
                require(scores.size == labels.size) {
                    "Output has ${scores.size} classes but labels have ${labels.size}"
                }
                val maxLogit = scores.maxOrNull() ?: error("Empty logits")
                val exponentials = scores.map { exp((it - maxLogit).toDouble()) }
                val denominator = exponentials.sum()
                return exponentials.indices
                    .sortedByDescending { exponentials[it] }
                    .take(topK)
                    .map { index ->
                        Prediction(
                            label = labels[index].replace('_', ' '),
                            confidence = (exponentials[index] / denominator).toFloat()
                        )
                    }
            }
        }
    }

    private fun imageToNchwFloat32(bitmap: Bitmap): FloatArray {
        // Preprocessor config: center-crop square, RGB 224x224, [0,1] scaling and ImageNet mean/std normalization
        val software = if (bitmap.config == Bitmap.Config.HARDWARE) {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        } else {
            bitmap
        }
        val cropSize = minOf(software.width, software.height)
        val cropLeft = (software.width - cropSize) / 2
        val cropTop = (software.height - cropSize) / 2
        val square = if (software.width == software.height && cropLeft == 0 && cropTop == 0) {
            software
        } else {
            Bitmap.createBitmap(software, cropLeft, cropTop, cropSize, cropSize)
        }
        val resized = Bitmap.createScaledBitmap(square, 224, 224, true)
        val pixels = IntArray(224 * 224)
        resized.getPixels(pixels, 0, 224, 0, 0, 224, 224)
        if (resized !== square) resized.recycle()
        if (square !== software) square.recycle()
        if (software !== bitmap) software.recycle()

        val plane = 224 * 224
        val out = FloatArray(3 * plane)
        val inv255 = 1.0f / 255.0f
        for (i in pixels.indices) {
            val px = pixels[i]
            val r = ((px shr 16) and 0xFF) * inv255
            val g = ((px shr 8) and 0xFF) * inv255
            val b = (px and 0xFF) * inv255
            out[i] = (r - 0.485f) / 0.229f
            out[plane + i] = (g - 0.456f) / 0.224f
            out[2 * plane + i] = (b - 0.406f) / 0.225f
        }
        return out
    }

    override fun close() {
        session.close()
        options.close()
    }

    companion object {
        const val MODEL_FILE = "swin_food101_q4.onnx"
        private const val LEGACY_FP32_MODEL_FILE = "swin_food101_fp32.onnx"
        const val LABELS_FILE = "food101_labels.txt"
        const val MODEL_URL =
            "https://huggingface.co/onnx-community/swin-finetuned-food101-ONNX/resolve/e5e50bfc6425aa546f3b4421ca8bd79d0dd610b8/onnx/model_q4.onnx"
        const val MODEL_SIZE_BYTES: Long = 60_448_784L
        const val MODEL_SHA256: String = "acfbf2d19eed6c5ede07c8d50c08f53efbaf2808ca74c144c154b6ba50db2881"
        private const val TAG = "FoodVision"

        @Volatile
        private var instance: Food101Classifier? = null

        private val lock = Mutex()

        /** True when the model is already downloaded on disk or bundled in APK assets. */
        fun isModelInstalled(context: Context): Boolean {
            val target = File(context.applicationContext.noBackupFilesDir, MODEL_FILE)
            if (target.isFile && target.length() == MODEL_SIZE_BYTES) return true
            return assetLength(context.applicationContext) == MODEL_SIZE_BYTES
        }

        /** True when a non-bundled downloaded copy exists in app-private storage. */
        fun isDownloadedFile(context: Context): Boolean {
            val appContext = context.applicationContext
            if (assetLength(appContext) == MODEL_SIZE_BYTES) return false
            val target = File(appContext.noBackupFilesDir, MODEL_FILE)
            return target.isFile && target.length() == MODEL_SIZE_BYTES
        }

        /** Downloads the pinned Food-101 ONNX model over HTTPS with exact size and SHA-256 verification. */
        suspend fun downloadModel(
            context: Context,
            onProgress: (Float) -> Unit = {},
        ): Result<File> = withContext(Dispatchers.IO) {
            lock.withLock {
                runCatching {
                    val appContext = context.applicationContext
                    val directory = appContext.noBackupFilesDir
                    if (!directory.exists()) directory.mkdirs()
                    val target = File(directory, MODEL_FILE)
                    if (target.isFile && target.length() == MODEL_SIZE_BYTES && sha256(target) == MODEL_SHA256) {
                        onProgress(1f)
                        return@runCatching target
                    }

                    val usable = directory.usableSpace
                    if (usable < MODEL_SIZE_BYTES + MIN_FREE_BYTES) {
                        throw IllegalStateException(
                            "Not enough free space for the AI model (need ${MODEL_SIZE_BYTES / 1024 / 1024} MB, " +
                                "available ${usable / 1024 / 1024} MB)"
                        )
                    }

                    val temporary = File(directory, "$MODEL_FILE.part")
                    temporary.delete()
                    var connection: HttpURLConnection? = null
                    try {
                        connection = (URL(MODEL_URL).openConnection() as HttpURLConnection).apply {
                            instanceFollowRedirects = true
                            connectTimeout = 20_000
                            readTimeout = 30_000
                            setRequestProperty("User-Agent", "Progress1Percent-Android")
                        }
                        val code = connection.responseCode
                        if (code !in 200..299) {
                            throw IllegalStateException("Model download failed (HTTP $code)")
                        }
                        val digest = MessageDigest.getInstance("SHA-256")
                        var totalRead = 0L
                        var lastReported = -1
                        connection.inputStream.use { input ->
                            FileOutputStream(temporary).use { output ->
                                val buffer = ByteArray(256 * 1024)
                                while (true) {
                                    val count = input.read(buffer)
                                    if (count < 0) break
                                    if (count > 0) {
                                        output.write(buffer, 0, count)
                                        digest.update(buffer, 0, count)
                                        totalRead += count
                                        val pct = ((totalRead * 100L) / MODEL_SIZE_BYTES).toInt().coerceIn(0, 99)
                                        if (pct != lastReported) {
                                            lastReported = pct
                                            withContext(Dispatchers.Main) { onProgress(pct / 100f) }
                                        }
                                    }
                                }
                                output.flush()
                            }
                        }
                        if (totalRead != MODEL_SIZE_BYTES || temporary.length() != MODEL_SIZE_BYTES) {
                            throw IllegalStateException(
                                "Incomplete AI model download ($totalRead of $MODEL_SIZE_BYTES bytes)"
                            )
                        }
                        val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
                        if (actualHash != MODEL_SHA256) {
                            throw IllegalStateException("AI model integrity verification failed")
                        }
                        if (!temporary.renameTo(target)) {
                            target.delete()
                            if (!temporary.renameTo(target)) {
                                throw IllegalStateException("Could not install the AI model file")
                            }
                        }
                        withContext(Dispatchers.Main) { onProgress(1f) }
                        Log.i(TAG, "Food vision model downloaded and verified (${target.length() / 1024 / 1024} MB)")
                        target
                    } catch (e: Throwable) {
                        temporary.delete()
                        throw e
                    } finally {
                        connection?.disconnect()
                    }
                }.onFailure { Log.e(TAG, "Food vision model download failed", it) }
            }
        }

        /** Deletes the on-demand downloaded model file to reclaim ~336 MB of device storage. */
        suspend fun deleteDownloadedModel(context: Context) = withContext(Dispatchers.IO) {
            lock.withLock {
                instance?.let {
                    runCatching { it.close() }
                    instance = null
                }
                val directory = context.applicationContext.noBackupFilesDir
                File(directory, MODEL_FILE).delete()
                File(directory, "$MODEL_FILE.part").delete()
            }
        }

        /**
         * Returns a ready classifier, preparing the model on first use.
         * Safe to call from any thread; concurrent callers share one session.
         * Failures are reported instead of being cached forever.
         */
        suspend fun prepare(context: Context): Result<Food101Classifier> =
            withContext(Dispatchers.IO) {
                instance?.let { return@withContext Result.success(it) }
                lock.withLock {
                    instance?.let { return@withLock Result.success(it) }
                    runCatching {
                        Food101Classifier(context.applicationContext).also { instance = it }
                    }.onFailure { Log.e(TAG, "Food vision model unavailable", it) }
                }
            }

        /** Drops the cached session so the next [prepare] call starts from scratch. */
        suspend fun reset() = withContext(Dispatchers.IO) {
            lock.withLock {
                instance?.let {
                    runCatching { it.close() }
                    instance = null
                }
            }
        }

        /** Returns the verified local model file, or materializes a bundled asset if present. */
        private fun materializeModel(context: Context): File {
            val directory = context.noBackupFilesDir
            if (!directory.exists()) directory.mkdirs()
            // Reclaim ~336 MB if an older FP32 model file is still sitting in noBackupFilesDir.
            File(directory, LEGACY_FP32_MODEL_FILE).delete()
            File(directory, "$LEGACY_FP32_MODEL_FILE.part").delete()
            val target = File(directory, MODEL_FILE)

            if (target.isFile && target.length() == MODEL_SIZE_BYTES && sha256(target) == MODEL_SHA256) {
                return target
            }

            val expected = assetLength(context)
            if (expected <= 0L) {
                throw ModelNotDownloadedException()
            }

            val usable = directory.usableSpace
            if (usable < expected + MIN_FREE_BYTES) {
                throw IllegalStateException(
                    "Not enough free space for the AI model (need ${expected / 1024 / 1024} MB, " +
                        "available ${usable / 1024 / 1024} MB)"
                )
            }

            val temporary = File(directory, "$MODEL_FILE.part")
            temporary.delete()
            try {
                context.assets.open(MODEL_FILE).use { input ->
                    FileOutputStream(temporary).use { output ->
                        input.copyTo(output, bufferSize = 256 * 1024)
                        output.flush()
                    }
                }
                if (temporary.length() != MODEL_SIZE_BYTES || sha256(temporary) != MODEL_SHA256) {
                    throw IllegalStateException("AI model integrity verification failed")
                }
                if (!temporary.renameTo(target)) {
                    target.delete()
                    if (!temporary.renameTo(target)) {
                        throw IllegalStateException("Could not install the AI model file")
                    }
                }
            } catch (e: Throwable) {
                temporary.delete()
                throw e
            }
            Log.i(TAG, "Food vision model installed in ${target.length() / 1024 / 1024} MB")
            return target
        }

        private fun sha256(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    if (count > 0) digest.update(buffer, 0, count)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }

        private fun assetLength(context: Context): Long = runCatching {
            context.assets.openFd(MODEL_FILE).use { it.length }
        }.getOrElse {
            runCatching { context.assets.open(MODEL_FILE).use { it.available().toLong() } }.getOrDefault(0L)
        }

        private const val MIN_FREE_BYTES = 64L * 1024 * 1024
    }
}

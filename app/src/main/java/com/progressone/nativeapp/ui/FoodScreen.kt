package com.progressone.nativeapp.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.progressone.nativeapp.data.FoodBarcodeCache
import com.progressone.nativeapp.data.FoodProductLookup
import com.progressone.nativeapp.data.LocalCoachEngine
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.NutritionMath
import com.progressone.nativeapp.data.ProductNutrition
import com.progressone.nativeapp.data.enabledModuleIds
import com.progressone.nativeapp.foodvision.Food101Classifier
import com.progressone.nativeapp.foodvision.FoodDatabase
import com.progressone.nativeapp.foodvision.FoodDishInfo
import com.progressone.nativeapp.foodvision.ItalianFoodCatalog
import com.progressone.nativeapp.foodvision.ItalianFoodItem
import com.progressone.nativeapp.foodvision.MacroEstimate
import com.progressone.nativeapp.foodvision.MacroModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.util.UUID
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    onOpen: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val language = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    val revision = store.revision
    val records by produceState<List<JSONObject>>(emptyList(), store, revision) {
        value = withContext(Dispatchers.IO) { store.all("food") }
    }
    val italianCatalog by produceState<List<ItalianFoodItem>>(emptyList(), context) {
        value = withContext(Dispatchers.IO) { ItalianFoodCatalog.load(context) }
    }

    var date by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<JSONObject?>(null) }
    var name by rememberSaveable { mutableStateOf("") }
    var group by rememberSaveable { mutableStateOf("Lunch") }
    var photo by rememberSaveable { mutableStateOf("") }
    var unsavedPhotos by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var notes by rememberSaveable { mutableStateOf("") }
    var portion by rememberSaveable { mutableStateOf("") }
    var autoSavePending by rememberSaveable { mutableStateOf(false) }
    var autoSaveDishId by rememberSaveable { mutableStateOf<String?>(null) }
    var autoSaveToast by remember { mutableStateOf("") }

    // AI Classification state
    var aiPredictions by remember { mutableStateOf<List<Food101Classifier.Prediction>>(emptyList()) }
    var aiStatusMessage by rememberSaveable { mutableStateOf("") }
    var aiRunning by remember { mutableStateOf(false) }
    var recognizedDishId by rememberSaveable { mutableStateOf("") }
    var selectedItalianFood by remember { mutableStateOf<ItalianFoodItem?>(null) }
    var aiAvailable by remember { mutableStateOf(true) }
    // "preparing" | "ready" | "failed" — the photo flow works in every state, it simply waits.
    var aiModelState by remember { mutableStateOf("preparing") }
    var aiMacros by remember { mutableStateOf<MacroEstimate?>(null) }
    var aiMacroBusy by remember { mutableStateOf(false) }
    var aiMacroStatus by rememberSaveable { mutableStateOf("") }
    var recognitionRequestId by remember { mutableLongStateOf(0L) }
    var macroRequestId by remember { mutableLongStateOf(0L) }
    var barcodeRequestId by remember { mutableLongStateOf(0L) }
    var recognitionJob by remember { mutableStateOf<Job?>(null) }
    var macroJob by remember { mutableStateOf<Job?>(null) }
    var editorError by remember { mutableStateOf("") }
    var targetsEditor by remember { mutableStateOf(false) }

    // User profile for portion estimation
    val heightCm = store.setting("user_height_cm", "").cleanNumber()
    val weightKg = store.setting("user_weight_kg", "").cleanNumber()
    val estimatedPortionGrams = estimatePortionGrams(heightCm, weightKg)

    // Daily macro targets (ported from the GitHub v1.1 Food module).
    val targetKcal = store.setting("food_target_kcal", "2200").cleanNumber().takeIf { it > 0 } ?: 2200.0
    val targetProtein = store.setting("food_target_protein", "120").cleanNumber().takeIf { it > 0 } ?: 120.0
    val targetCarbs = store.setting("food_target_carbs", "260").cleanNumber().takeIf { it > 0 } ?: 260.0
    val targetFat = store.setting("food_target_fat", "70").cleanNumber().takeIf { it > 0 } ?: 70.0
    val enabledIds = remember(store.revision) { store.enabledModuleIds() }
    val sleepTarget = remember(store.revision) {
        (store.setting("sleep_target_hours", "8").toDoubleOrNull() ?: 8.0).coerceIn(4.0, 12.0)
    }
    val coachInsight = remember(snapshot, enabledIds, date, targetKcal, targetProtein, sleepTarget) {
        LocalCoachEngine.food(
            snapshot = snapshot,
            enabledModules = enabledIds,
            targetKcal = targetKcal,
            targetProtein = targetProtein,
            sleepTargetHours = sleepTarget,
            date = date,
        )
    }

    var aiDownloadProgress by remember { mutableStateOf<Float?>(null) }
    var aiDownloadError by remember { mutableStateOf("") }

    // Preload the ONNX models when entering the Food screen.
    // MacroModel (~7 MB) is always bundled; Food101Classifier (~336 MB) is optional on-demand.
    LaunchedEffect(Unit) {
        MacroModel.prepare(context)
        val installed = withContext(Dispatchers.IO) { Food101Classifier.isModelInstalled(context) }
        if (!installed) {
            aiAvailable = false
            aiModelState = "not_downloaded"
        } else {
            val result = Food101Classifier.prepare(context)
            aiAvailable = result.isSuccess
            aiModelState = if (result.isSuccess) "ready" else "failed"
            if (result.isFailure) {
                aiStatusMessage = "AI food recognition unavailable: ${result.exceptionOrNull()?.message ?: "model error"}"
            }
        }
    }

    // One-tap auto-save: photo → vision AI → macro AI → saved meal, no typing
    LaunchedEffect(autoSavePending, autoSaveDishId, photo, date, group, portion, recognizedDishId, aiMacros) {
        val dishId = autoSaveDishId ?: return@LaunchedEffect
        val dish = FoodDatabase.getDish(dishId) ?: return@LaunchedEffect
        if (!autoSavePending || photo.isBlank()) return@LaunchedEffect
        try {
            val ai = aiMacros
            val serving = numeric(portion) ?: ai?.portionGrams
            if (serving == null || serving <= 0) return@LaunchedEffect
            val per100 = if (ai != null && ai.portionGrams > 0) {
                listOf(
                    ai.calories / ai.portionGrams * 100.0,
                    ai.protein / ai.portionGrams * 100.0,
                    ai.carbs / ai.portionGrams * 100.0,
                    ai.fat / ai.portionGrams * 100.0
                )
            } else {
                listOf(dish.kcalPer100g, dish.proteinPer100g, dish.carbsPer100g, dish.fatPer100g)
            }
            val totals = NutritionMath.totalsForLabel(
                per100[0], per100[1], per100[2], per100[3], serving
            )
            val scoreRes = FoodDatabase.calculateIntelligentScore(
                kcal = totals.kcal, protein = totals.protein, carbs = totals.carbs,
                fat = totals.fat, portionGrams = serving, baseScore = dish.healthScore
            )
            val item = LocalStore.obj(
                "id" to LocalStore.freshId(),
                "date" to date,
                "meal" to group,
                "name" to dish.displayName,
                "photo" to photo,
                "portion" to (ai?.portionLabel ?: portion),
                "notes" to "",
                "kcal" to totals.kcal,
                "protein" to totals.protein,
                "carbs" to totals.carbs,
                "fat" to totals.fat,
                "nutritionKnown" to true,
                "foodScore" to scoreRes.score,
                "foodGrade" to scoreRes.grade,
                "dishId" to dish.id,
                "portionGrams" to serving.toString(),
                "per100kcal" to per100[0].toString(),
                "per100protein" to per100[1].toString(),
                "per100carbs" to per100[2].toString(),
                "per100fat" to per100[3].toString(),
                "barcode" to "",
                "nutritionSource" to if (ai != null) "macro_model" else "ai_food101",
                "macroSource" to (ai?.source ?: "FoodDatabase")
            )
            if (!store.put("food", item)) {
                error("The meal could not be saved")
            }
            unsavedPhotos.forEach { store.cleanupUnreferencedPhoto(it) }
            unsavedPhotos = emptyList()
            autoSavePending = false
            autoSaveDishId = null
            autoSaveToast = "Saved: ${dish.displayName} · ${totals.kcal.roundToInt()} kcal · ${scoreRes.grade}"
        } catch (e: Exception) {
            autoSavePending = false
            autoSaveDishId = null
            autoSaveToast = "Auto-save failed: ${e.localizedMessage ?: "error"}"
        }
    }

    LaunchedEffect(autoSaveToast) {
        if (autoSaveToast.isNotBlank()) {
            kotlinx.coroutines.delay(3500)
            autoSaveToast = ""
        }
    }

    // Camera / barcode states
    var pendingCameraName by rememberSaveable { mutableStateOf("") }
    var barcodeCameraName by rememberSaveable { mutableStateOf("") }
    var deleteConfirm by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    var barcodeStatus by remember { mutableStateOf("") }
    var barcodeBusy by remember { mutableStateOf(false) }
    var fromBarcode by remember { mutableStateOf(false) }
    var barcodeNutrition by remember { mutableStateOf<ProductNutrition?>(null) }

    fun runMacroAi(dish: FoodDishInfo?, label: String = name) {
        val requestLabel = label.trim()
        if (requestLabel.isBlank()) return
        val requestDishId = dish?.id.orEmpty()
        val requestPortion = numeric(portion)
        val requestId = ++macroRequestId
        macroJob?.cancel()
        aiMacroBusy = true
        aiMacroStatus = "Estimating macros with the on-device model…"
        macroJob = scope.launch {
            try {
                val estimate = MacroModel.estimate(requestLabel, dish, requestPortion)
                val stillCurrent = requestId == macroRequestId &&
                    requestLabel == name.trim() &&
                    requestDishId == recognizedDishId &&
                    requestPortion == numeric(portion)
                if (!stillCurrent) return@launch
                aiMacros = estimate
                portion = estimate.portionGrams.roundToInt().toString()
                aiMacroStatus = "Macros from ${estimate.source} · ${estimate.portionLabel}"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (requestId == macroRequestId) {
                    aiMacroStatus = "Macro estimation failed: ${e.localizedMessage ?: "error"}"
                }
            } finally {
                if (requestId == macroRequestId) aiMacroBusy = false
            }
        }
    }

    fun applyPresetDish(dish: FoodDishInfo) {
        macroRequestId++
        macroJob?.cancel()
        aiMacroBusy = false
        fromBarcode = false
        barcodeNutrition = null
        barcodeStatus = ""
        selectedItalianFood = null
        recognizedDishId = dish.id
        name = dish.displayName
        aiMacros = null
        aiMacroStatus = ""
        editorError = ""
        if (portion.isBlank()) portion = estimatedPortionGrams.roundToInt().toString()
    }

    fun applyItalianFood(item: ItalianFoodItem) {
        val dishInfo = ItalianFoodCatalog.toFoodDishInfo(item, language)
        macroRequestId++
        macroJob?.cancel()
        aiMacroBusy = false
        fromBarcode = false
        barcodeNutrition = null
        barcodeStatus = ""
        selectedItalianFood = item
        recognizedDishId = item.id
        name = dishInfo.displayName
        portion = item.defaultServingGrams.roundToInt().toString()
        aiMacros = null
        aiMacroStatus = ""
        editorError = ""
    }

    fun runAiRecognition(photoPath: String) {
        if (photoPath.isBlank()) return
        val requestId = ++recognitionRequestId
        recognitionJob?.cancel()
        macroRequestId++
        macroJob?.cancel()
        aiMacroBusy = false
        aiPredictions = emptyList()
        aiMacros = null
        aiMacroStatus = ""
        recognizedDishId = ""
        selectedItalianFood = null
        recognitionJob = scope.launch {
            aiRunning = true
            try {
                // The model may still be preparing (first launch copies ~336 MB).
                // Wait for it instead of refusing the scan.
                if (!aiAvailable) aiStatusMessage = "Preparing on-device AI model…"
                val classifier = Food101Classifier.prepare(context).getOrElse { error ->
                    aiAvailable = false
                    if (error is Food101Classifier.ModelNotDownloadedException) {
                        aiModelState = "not_downloaded"
                        aiStatusMessage = "Photo saved. Download the optional Food Vision AI (336 MB) to auto-detect dishes, or type the meal name below for instant Macro AI."
                        return@launch
                    }
                    aiModelState = "failed"
                    throw error
                }
                if (requestId != recognitionRequestId || photo != photoPath) return@launch
                aiAvailable = true
                aiModelState = "ready"
                aiStatusMessage = "Analyzing your meal with on-device AI…"
                val bitmap = withContext(Dispatchers.IO) {
                    decodeFoodPhoto(store.photoFile(photoPath), 500)
                } ?: error("Could not load photo for AI analysis")

                val predictions = withContext(Dispatchers.Default) {
                    try {
                        classifier.classify(bitmap, topK = 4)
                    } finally {
                        bitmap.recycle()
                    }
                }
                if (requestId != recognitionRequestId || photo != photoPath) return@launch
                aiPredictions = predictions
                if (predictions.isNotEmpty()) {
                    val top = predictions.first()
                    val confidencePct = (top.confidence * 100).roundToInt()
                    if (top.confidence >= 0.35f) {
                        aiStatusMessage = "AI identified: ${top.label.replaceFirstChar { it.uppercase() }} ($confidencePct% match)"
                    } else {
                        aiStatusMessage = "Low confidence: ${top.label.replaceFirstChar { it.uppercase() }} ($confidencePct% match). Tap a suggestion or correct the name."
                    }
                    val dish = FoodDatabase.getDish(top.label)
                    if (dish != null) {
                        portion = estimatedPortionGrams.roundToInt().toString()
                        applyPresetDish(dish)
                        // Second model: estimate macros for the recognised dish.
                        aiMacroStatus = "Estimating macros with the on-device model…"
                        val estimate = MacroModel.estimate(dish.displayName, dish)
                        if (requestId != recognitionRequestId || photo != photoPath) return@launch
                        aiMacros = estimate
                        portion = estimate.portionGrams.roundToInt().toString()
                        aiMacroStatus = "Macros from ${estimate.source} · ${estimate.portionLabel}"
                        // One-tap auto-save when AI is confident — no typing needed
                        if (top.confidence >= 0.6f && !showEditor) {
                            autoSaveDishId = dish.id
                            autoSavePending = true
                        }
                    } else {
                        val dishTitle = top.label.replaceFirstChar { it.uppercase() }
                        if (name.isBlank() || name == "Meal") name = dishTitle
                        portion = estimatedPortionGrams.roundToInt().toString()
                        aiMacroStatus = "Estimating macros with the on-device model…"
                        val estimate = runCatching { MacroModel.estimate(dishTitle, null) }.getOrNull()
                        if (requestId != recognitionRequestId || photo != photoPath) return@launch
                        aiMacros = estimate
                        if (estimate != null) {
                            portion = estimate.portionGrams.roundToInt().toString()
                            aiMacroStatus = "Macros from ${estimate.source} · ${estimate.portionLabel}"
                        } else {
                            aiMacroStatus = ""
                        }
                    }
                } else {
                    aiStatusMessage = "No recognized food item detected in picture."
                    portion = estimatedPortionGrams.roundToInt().toString()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: OutOfMemoryError) {
                if (requestId == recognitionRequestId) {
                    aiStatusMessage = "The photo or AI model needs more memory. Close other apps and retry with a smaller photo."
                    aiModelState = "failed"
                    aiAvailable = false
                }
            } catch (t: Throwable) {
                if (requestId == recognitionRequestId) {
                    aiStatusMessage = "AI analysis error: ${t.localizedMessage ?: t.javaClass.simpleName}"
                }
            } finally {
                if (requestId == recognitionRequestId) aiRunning = false
            }
        }
    }

    fun restoreBarcodeNutrition(record: JSONObject): ProductNutrition? {
        fun finitePer100(key: String): Double? {
            if (!record.has(key) || record.isNull(key)) return null
            val value = record.optDouble(key, Double.NaN)
            return value.takeIf { it.isFinite() && it >= 0.0 && it <= 100_000.0 }
        }
        val kcal = finitePer100("per100kcal")
        val protein = finitePer100("per100protein")
        val carbs = finitePer100("per100carbs")
        val fat = finitePer100("per100fat")
        if (kcal != null && protein != null && carbs != null && fat != null) {
            return ProductNutrition(
                record.optString("name").ifBlank { "Scanned food" },
                record.optString("barcode"),
                kcal,
                protein,
                carbs,
                fat,
            )
        }

        // Older records may only contain totals. Reconstruct the per-100g
        // values from the saved portion instead of silently replacing them
        // with zeroes when the meal is edited.
        val grams = record.optString("portion").toDoubleOrNull()
        if (grams != null && grams > 0.0 && record.optBoolean("nutritionKnown")) {
            fun total(key: String): Double? {
                val value = record.optDouble(key, Double.NaN)
                return value.takeIf { it.isFinite() && it >= 0.0 }
            }
            val totalKcal = total("kcal")
            val totalProtein = total("protein")
            val totalCarbs = total("carbs")
            val totalFat = total("fat")
            if (totalKcal != null && totalProtein != null && totalCarbs != null && totalFat != null) {
                return ProductNutrition(
                    record.optString("name").ifBlank { "Scanned food" },
                    record.optString("barcode"),
                    totalKcal / grams * 100.0,
                    totalProtein / grams * 100.0,
                    totalCarbs / grams * 100.0,
                    totalFat / grams * 100.0,
                )
            }
        }
        return null
    }

    fun loadEditor(record: JSONObject? = null) {
        recognitionRequestId++
        recognitionJob?.cancel()
        macroRequestId++
        macroJob?.cancel()
        barcodeRequestId++
        aiRunning = false
        aiMacroBusy = false
        editorError = ""
        editing = record
        name = record?.optString("name").orEmpty()
        group = record?.optString("meal", "Lunch") ?: "Lunch"
        photo = record?.optString("photo").orEmpty()
        notes = record?.optString("notes").orEmpty()
        portion = record?.optString("portion").orEmpty()
        aiPredictions = emptyList()
        aiStatusMessage = ""
        aiMacroStatus = ""
        aiMacros = record?.takeIf { it.optString("nutritionSource") == "macro_model" }?.let { saved ->
            val grams = saved.optDouble("portionGrams", 0.0)
            if (grams > 0) MacroEstimate(
                calories = saved.optDouble("kcal", 0.0),
                protein = saved.optDouble("protein", 0.0),
                carbs = saved.optDouble("carbs", 0.0),
                fat = saved.optDouble("fat", 0.0),
                portionGrams = grams,
                portionLabel = saved.optString("portion", "saved portion"),
                source = saved.optString("macroSource", "On-device macro model (saved)")
            ) else null
        }
        recognizedDishId = record?.optString("dishId").orEmpty()
        selectedItalianFood = if (
            record?.optString("nutritionSource") == "italian_catalog" ||
            (recognizedDishId.isNotBlank() && FoodDatabase.getDish(recognizedDishId) == null)
        ) {
            ItalianFoodCatalog.findById(italianCatalog, recognizedDishId)
        } else {
            null
        }
        barcode = record?.optString("barcode").orEmpty()
        fromBarcode = record?.optString("nutritionSource") == "openfoodfacts"
        barcodeNutrition = if (fromBarcode && record != null) {
            restoreBarcodeNutrition(record)
        } else null
        barcodeStatus = if (barcodeNutrition == null && fromBarcode) {
            "The saved product nutrition is unavailable. Look up the barcode again before saving."
        } else ""
        deleteConfirm = ""
        showEditor = true

        if (record == null && photo.isNotBlank()) {
            runAiRecognition(photo)
        }
    }

    fun markUnsavedPhoto(name: String) {
        if (name.isNotBlank() && name !in unsavedPhotos) unsavedPhotos = unsavedPhotos + name
    }

    /** Remove editor-only photos which were cancelled or superseded. */
    fun cleanupUnsavedPhotos(keep: String? = null) {
        unsavedPhotos.forEach { name ->
            if (name != keep) store.cleanupUnreferencedPhoto(name)
        }
        unsavedPhotos = if (keep == null) emptyList() else unsavedPhotos.filter { it == keep }
    }

    /** Close the editor and remove newly captured photos which were never persisted. */
    fun dismissEditor() {
        recognitionRequestId++
        recognitionJob?.cancel()
        macroRequestId++
        macroJob?.cancel()
        barcodeRequestId++
        aiRunning = false
        aiMacroBusy = false
        showEditor = false
        cleanupUnsavedPhotos()
    }

    suspend fun saveBitmap(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val outputName = "food_${UUID.randomUUID()}.jpg"
        store.withMediaLock {
            val file = store.photoFile(outputName) ?: error("Invalid food photo")
            val temporary = File(store.photoDirectory, ".$outputName.${UUID.randomUUID()}.tmp")
            try {
                temporary.outputStream().use { output ->
                    check(bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)) {
                        "Unable to encode the selected photo"
                    }
                    output.fd.sync()
                }
                check(temporary.renameTo(file)) { "Unable to save the selected photo" }
                outputName
            } finally {
                temporary.delete()
            }
        }
    }

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            showEditor = true
            scope.launch {
                var bitmap: Bitmap? = null
                try {
                    bitmap = withContext(Dispatchers.IO) { decodeFoodSource(context, uri) }
                        ?: error("The selected image could not be decoded")
                    val savedName = saveBitmap(bitmap)
                    markUnsavedPhoto(savedName)
                    photo = savedName
                    // runAiRecognition owns the busy flag, otherwise the scan would be skipped.
                    runAiRecognition(savedName)
                } catch (e: OutOfMemoryError) {
                    aiStatusMessage = "This photo is too large to process safely. Choose a smaller image."
                } catch (e: Exception) {
                    aiStatusMessage = "Unable to read photo: ${e.localizedMessage}"
                } finally {
                    bitmap?.recycle()
                }
            }
        }
    }

    val cameraPreviewFallback = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { previewBitmap ->
        if (previewBitmap != null) {
            showEditor = true
            scope.launch {
                try {
                    val savedName = saveBitmap(previewBitmap)
                    markUnsavedPhoto(savedName)
                    photo = savedName
                    runAiRecognition(savedName)
                } catch (e: Exception) {
                    aiStatusMessage = "Unable to save camera photo: ${e.localizedMessage}"
                }
            }
        }
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val capturedName = pendingCameraName
        pendingCameraName = ""
        runCatching {
            val capturedFile = store.photoFile(capturedName)
            if (ok && capturedName.isNotBlank() && capturedFile != null && capturedFile.isFile && capturedFile.length() > 0L) {
                markUnsavedPhoto(capturedName)
                photo = capturedName
                showEditor = true
                runAiRecognition(capturedName)
            } else {
                if (capturedName.isNotBlank()) store.cleanupUnreferencedPhoto(capturedName)
                if (ok) aiStatusMessage = "The camera did not return a readable photo."
            }
        }.onFailure { err ->
            if (capturedName.isNotBlank()) runCatching { store.cleanupUnreferencedPhoto(capturedName) }
            aiStatusMessage = "Camera result error: ${err.localizedMessage ?: err.javaClass.simpleName}"
        }
    }

    fun startCamera() {
        runCatching {
            val fileName = "food_${UUID.randomUUID()}.jpg"
            val file = store.photoFile(fileName) ?: error("Cannot create camera file")
            file.parentFile?.mkdirs()
            if (!file.exists()) file.createNewFile()
            pendingCameraName = fileName
            camera.launch(FileProvider.getUriForFile(context, "${context.packageName}.files", file))
        }.onFailure {
            pendingCameraName = ""
            runCatching { cameraPreviewFallback.launch(null) }
                .onFailure { err -> aiStatusMessage = "Camera unavailable: ${err.localizedMessage}" }
        }
    }

    fun resetDraftForQuickCapture() {
        if (!showEditor) {
            recognitionRequestId++
            recognitionJob?.cancel()
            macroRequestId++
            macroJob?.cancel()
            barcodeRequestId++
            aiRunning = false
            aiMacroBusy = false
            editorError = ""
            editing = null
            name = ""
            photo = ""
            notes = ""
            portion = ""
            aiPredictions = emptyList()
            aiStatusMessage = ""
            aiMacroStatus = ""
            aiMacros = null
            recognizedDishId = ""
            selectedItalianFood = null
            barcode = ""
            fromBarcode = false
            barcodeNutrition = null
            barcodeStatus = ""
            deleteConfirm = ""
        }
    }

    fun startQuickPhotoCamera() {
        resetDraftForQuickCapture()
        startCamera()
    }

    fun startQuickGallery() {
        resetDraftForQuickCapture()
        gallery.launch("image/*")
    }

    suspend fun loadBarcodeProduct(code: String) {
        val requestId = ++barcodeRequestId
        barcodeBusy = true
        barcodeStatus = ""
        try {
            val cleaned = code.filterNot { it == ' ' || it == '-' }.trim()
            val canonicalCode = FoodProductLookup.canonicalBarcode(cleaned)
            val cached = withContext(Dispatchers.IO) {
                FoodBarcodeCache.get(context, canonicalCode)
            }
            val fromCache = cached != null
            val product = cached ?: FoodProductLookup.byBarcode(cleaned).also { fetched ->
                withContext(Dispatchers.IO) {
                    FoodBarcodeCache.put(context, fetched)
                }
            }
            if (requestId != barcodeRequestId) return
            name = product.name
            barcode = product.barcode
            barcodeNutrition = product
            fromBarcode = true
            macroRequestId++
            macroJob?.cancel()
            aiMacroBusy = false
            aiMacros = null
            recognizedDishId = ""
            selectedItalianFood = null
            aiPredictions = emptyList()
            barcodeStatus = if (fromCache) {
                "${tr("Barcode found in offline cache")} · ${product.name}"
            } else {
                "${tr("Product loaded")}: ${product.name}"
            }
            if (portion.isBlank()) portion = estimatedPortionGrams.roundToInt().toString()
        } catch (e: Exception) {
            if (requestId == barcodeRequestId) {
                barcodeStatus = e.message ?: tr("Product unavailable.")
                fromBarcode = false
                barcodeNutrition = null
            }
        } finally {
            if (requestId == barcodeRequestId) barcodeBusy = false
        }
    }

    fun lookupBarcode(code: String = barcode) {
        if (barcodeBusy) return
        scope.launch { loadBarcodeProduct(code) }
    }

    val barcodeCamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val fileName = barcodeCameraName
        if (ok && fileName.isNotBlank()) scope.launch {
            barcodeBusy = true
            var bitmap: Bitmap? = null
            try {
                bitmap = withContext(Dispatchers.IO) {
                    decodeFoodPhoto(store.photoFile(fileName), 2200)
                } ?: error("Unable to read barcode image")
                val options = BarcodeScannerOptions.Builder().setBarcodeFormats(
                    Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E
                ).build()
                val scanner = BarcodeScanning.getClient(options)
                val matches = try {
                    scanner.process(InputImage.fromBitmap(bitmap, 0)).await()
                } finally { scanner.close() }
                val match = matches.firstNotNullOfOrNull { candidate ->
                    val raw = candidate.rawValue ?: return@firstNotNullOfOrNull null
                    val upcE = candidate.format == Barcode.FORMAT_UPC_E
                    if (!FoodProductLookup.validBarcode(raw, upcE)) null
                    else FoodProductLookup.canonicalBarcode(raw, upcE) to upcE
                } ?: error("No readable barcode found in photo.")
                barcode = match.first
                loadBarcodeProduct(match.first)
            } catch (e: OutOfMemoryError) {
                barcodeStatus = "The barcode photo needs too much memory. Close other apps and retry."
            } catch (e: Exception) {
                barcodeStatus = e.localizedMessage ?: "Barcode not recognized"
            } finally {
                bitmap?.recycle()
                barcodeBusy = false
                withContext(Dispatchers.IO) { store.cleanupUnreferencedPhoto(fileName) }
                barcodeCameraName = ""
            }
        } else {
            store.cleanupUnreferencedPhoto(fileName)
            barcodeCameraName = ""
        }
    }

    fun startBarcodeCamera() {
        runCatching {
            val fileName = "barcode_${UUID.randomUUID()}.jpg"
            val file = store.photoFile(fileName) ?: error("Unable to create scan image")
            file.parentFile?.mkdirs()
            barcodeCameraName = fileName
            barcodeCamera.launch(FileProvider.getUriForFile(context, "${context.packageName}.files", file))
        }.onFailure { barcodeStatus = "Camera unavailable: ${it.localizedMessage}" }
    }

    val dayMeals = remember(records, date) { records.filter { it.optString("date") == date } }
    val knownMeals = remember(dayMeals) {
        dayMeals.filter { meal ->
            meal.optBoolean("nutritionKnown", meal.optDouble("kcal", 0.0) > 0.0)
        }
    }
    val totalKcal = knownMeals.sumOf { it.optDouble("kcal", 0.0) }
    val totalProtein = knownMeals.sumOf { it.optDouble("protein", 0.0) }
    val totalCarbs = knownMeals.sumOf { it.optDouble("carbs", 0.0) }
    val totalFat = knownMeals.sumOf { it.optDouble("fat", 0.0) }

    val dayScores = knownMeals.mapNotNull {
        if (it.has("foodScore") && it.optInt("foodScore") > 0) it.optInt("foodScore")
        else null
    }
    val dayAverageScore = if (dayScores.isNotEmpty()) dayScores.average().roundToInt() else null
    val dayAverageGrade = dayAverageScore?.let { s ->
        when {
            s >= 85 -> "A+"
            s >= 75 -> "A"
            s >= 60 -> "B"
            s >= 45 -> "C"
            else -> "D"
        }
    }

    val hasDownloadedVisionModel = remember(aiModelState, aiDownloadProgress) {
        Food101Classifier.isDownloadedFile(context)
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                PageHeading("NUTRITION", "Food", "")
            }

            item {
                CoachCard(
                    insight = coachInsight,
                    onAction = { route ->
                        if (route == "food") startQuickPhotoCamera() else onOpen(route)
                    }
                )
            }

            if (!showEditor && aiStatusMessage.isNotBlank()) {
                item {
                    FrostCard(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = Ice, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(aiStatusMessage, style = MaterialTheme.typography.bodySmall, color = Ice)
                        }
                    }
                }
            }

            if (aiModelState == "not_downloaded" || aiDownloadProgress != null) {
                item {
                    FrostCard(Modifier.fillMaxWidth()) {
                        Eyebrow("ON-DEVICE VISION AI · 58 MB", Ice)
                        Text(
                            tr("Install the compact Food-101 vision model for offline photo dish recognition."),
                            color = Mist,
                            style = MaterialTheme.typography.bodySmall
                        )
                        val progress = aiDownloadProgress
                        if (progress != null) {
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progress.coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(7.dp),
                                color = Mint
                            )
                            Text(
                                "${tr("Downloading & verifying SHA-256…")} ${(progress * 100).roundToInt()}%",
                                color = Ice,
                                style = MaterialTheme.typography.labelSmall
                            )
                        } else {
                            if (aiDownloadError.isNotBlank()) {
                                Text(
                                    aiDownloadError,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    aiDownloadError = ""
                                    aiDownloadProgress = 0f
                                    scope.launch {
                                        val downloaded = Food101Classifier.downloadModel(context) { pct ->
                                            aiDownloadProgress = pct
                                        }
                                        if (downloaded.isSuccess) {
                                            val ready = Food101Classifier.prepare(context)
                                            aiAvailable = ready.isSuccess
                                            aiModelState = if (ready.isSuccess) "ready" else "failed"
                                            if (ready.isFailure) {
                                                aiDownloadError = ready.exceptionOrNull()?.message ?: "Failed to initialize model"
                                            }
                                        } else {
                                            aiDownloadError = downloaded.exceptionOrNull()?.message ?: "Download failed"
                                        }
                                        aiDownloadProgress = null
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(tr("Download Food Vision AI (58 MB)"))
                            }
                        }
                    }
                }
            }

            if (aiModelState == "ready" && hasDownloadedVisionModel && aiDownloadProgress == null) {
                item {
                    FrostCard(Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Eyebrow("ON-DEVICE VISION AI READY", Mint)
                                Text(
                                    tr("Food-101 model installed (336 MB). Remove anytime to free storage."),
                                    color = Mist,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            TextButton(onClick = {
                                scope.launch {
                                    Food101Classifier.deleteDownloadedModel(context)
                                    aiAvailable = false
                                    aiModelState = "not_downloaded"
                                }
                            }) {
                                Text(tr("Remove"))
                            }
                        }
                    }
                }
            }

            item {
                FoodSummaryCard(
                    date = date,
                    onDateChange = { date = it },
                    dayAverageScore = dayAverageScore,
                    dayAverageGrade = dayAverageGrade,
                    totalKcal = totalKcal,
                    totalProtein = totalProtein,
                    totalCarbs = totalCarbs,
                    totalFat = totalFat,
                    targetKcal = targetKcal,
                    targetProtein = targetProtein,
                    targetCarbs = targetCarbs,
                    targetFat = targetFat,
                    aiModelState = aiModelState,
                    onEditTargets = { targetsEditor = true },
                    onQuickPhotoCamera = ::startQuickPhotoCamera,
                    onQuickGallery = ::startQuickGallery,
                    onManualEntry = { loadEditor() },
                )
            }

            foodMealList(
                dayMeals = dayMeals,
                photoFileFor = { store.photoFile(it) },
                onAddMeal = { loadEditor() },
                onSelectMeal = { loadEditor(it) },
            )

            item { Spacer(Modifier.height(16.dp)) }
        }

        if (autoSaveToast.isNotBlank()) {
            Box(Modifier.align(Alignment.BottomCenter).padding(16.dp)) {
                FrostCard(Modifier.widthIn(max = 320.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Ice,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            autoSaveToast,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }
    }

    // ---- Auto nutrition editor — no grams/type typing required ----
    if (showEditor) {
        FoodMealEditorDialog(
            editing = editing,
            date = date,
            name = name,
            group = group,
            photo = photo,
            photoFile = store.photoFile(photo),
            notes = notes,
            portion = portion,
            barcode = barcode,
            barcodeStatus = barcodeStatus,
            barcodeBusy = barcodeBusy,
            fromBarcode = fromBarcode,
            barcodeNutrition = barcodeNutrition,
            aiRunning = aiRunning,
            aiStatusMessage = aiStatusMessage,
            aiPredictions = aiPredictions,
            recognizedDishId = recognizedDishId,
            italianCatalog = italianCatalog,
            selectedItalianFood = selectedItalianFood,
            aiMacros = aiMacros,
            aiMacroBusy = aiMacroBusy,
            aiMacroStatus = aiMacroStatus,
            editorError = editorError,
            deleteConfirm = deleteConfirm,
            onDismiss = ::dismissEditor,
            onStartCamera = ::startCamera,
            onStartGallery = { gallery.launch("image/*") },
            onStartBarcodeCamera = ::startBarcodeCamera,
            onBarcodeChange = { value -> barcode = value.filter(Char::isDigit).take(14) },
            onLookupBarcode = { lookupBarcode() },
            onSelectPresetDish = ::applyPresetDish,
            onSelectItalianFood = ::applyItalianFood,
            onSelectCustomPrediction = { pred ->
                name = pred.label.replaceFirstChar { it.uppercase() }
                recognizedDishId = pred.label.replace(' ', '_')
                selectedItalianFood = null
                aiMacros = null
                aiMacroStatus = ""
            },
            onNameChange = { input ->
                val next = input.take(100)
                if (next != name) {
                    name = next
                    macroRequestId++
                    macroJob?.cancel()
                    aiMacroBusy = false
                    aiMacros = null
                    aiMacroStatus = ""
                    val selectedDish = selectedItalianFood?.let { ItalianFoodCatalog.toFoodDishInfo(it, language) }
                        ?: FoodDatabase.getDish(recognizedDishId)
                    if (selectedDish != null &&
                        !next.trim().equals(selectedDish.displayName, ignoreCase = true)
                    ) {
                        recognizedDishId = ""
                        selectedItalianFood = null
                    }
                    editorError = ""
                }
            },
            onGroupChange = { group = it },
            onEstimateMacros = { dish, currentName -> runMacroAi(dish, currentName) },
            onPortionChange = {
                portion = it.take(8)
                // A manual portion change keeps the AI per-100g values but
                // rescales the totals; no need to discard the estimate.
            },
            onDeleteClick = { editId ->
                if (deleteConfirm == editId) {
                    store.remove("food", editId)
                    dismissEditor()
                    deleteConfirm = ""
                } else deleteConfirm = editId
            },
            onSaveMeal = { item, oldPhoto ->
                if (!store.put("food", item)) {
                    editorError = "The meal could not be saved. Check the date and try again."
                } else {
                    if (!oldPhoto.isNullOrBlank() && oldPhoto != photo) {
                        store.cleanupUnreferencedPhoto(oldPhoto)
                    }
                    dismissEditor()
                }
            },
        )
    }

    if (targetsEditor) {
        var kcalText by remember { mutableStateOf(targetKcal.roundToInt().toString()) }
        var proteinText by remember { mutableStateOf(targetProtein.roundToInt().toString()) }
        var carbsText by remember { mutableStateOf(targetCarbs.roundToInt().toString()) }
        var fatText by remember { mutableStateOf(targetFat.roundToInt().toString()) }
        val parsedKcal = numeric(kcalText)?.takeIf { it in 1.0..100_000.0 }
        val parsedProtein = numeric(proteinText)?.takeIf { it in 1.0..10_000.0 }
        val parsedCarbs = numeric(carbsText)?.takeIf { it in 1.0..10_000.0 }
        val parsedFat = numeric(fatText)?.takeIf { it in 1.0..10_000.0 }
        val targetsValid = parsedKcal != null && parsedProtein != null &&
            parsedCarbs != null && parsedFat != null
        BottomSheetFrame("Daily targets", { targetsEditor = false }) {
            FormField("Calories (kcal)", kcalText, { kcalText = it.take(9) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            FormField("Protein (g)", proteinText, { proteinText = it.take(9) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            FormField("Carbs (g)", carbsText, { carbsText = it.take(9) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            FormField("Fat (g)", fatText, { fatText = it.take(9) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            if (!targetsValid) {
                Text(
                    tr("Enter finite, plausible daily targets."),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(onClick = {
                val safeKcal = parsedKcal ?: return@Button
                val safeProtein = parsedProtein ?: return@Button
                val safeCarbs = parsedCarbs ?: return@Button
                val safeFat = parsedFat ?: return@Button
                store.setSetting("food_target_kcal", safeKcal.toString())
                store.setSetting("food_target_protein", safeProtein.toString())
                store.setSetting("food_target_carbs", safeCarbs.toString())
                store.setSetting("food_target_fat", safeFat.toString())
                targetsEditor = false
            }, Modifier.fillMaxWidth(), enabled = targetsValid) { Text(tr("Save targets")) }
        }
    }
}

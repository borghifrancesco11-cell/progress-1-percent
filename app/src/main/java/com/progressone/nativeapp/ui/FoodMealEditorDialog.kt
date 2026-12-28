package com.progressone.nativeapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.FoodProductLookup
import com.progressone.nativeapp.data.InputValidation
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.NutritionMath
import com.progressone.nativeapp.data.ProductNutrition
import com.progressone.nativeapp.foodvision.Food101Classifier
import com.progressone.nativeapp.foodvision.FoodDatabase
import com.progressone.nativeapp.foodvision.FoodDishInfo
import com.progressone.nativeapp.foodvision.MacroEstimate
import com.progressone.nativeapp.foodvision.NutritionalScoreResult
import org.json.JSONObject
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FoodMealEditorDialog(
    editing: JSONObject?,
    date: String,
    name: String,
    group: String,
    photo: String,
    photoFile: File?,
    notes: String,
    portion: String,
    barcode: String,
    barcodeStatus: String,
    barcodeBusy: Boolean,
    fromBarcode: Boolean,
    barcodeNutrition: ProductNutrition?,
    aiRunning: Boolean,
    aiStatusMessage: String,
    aiPredictions: List<Food101Classifier.Prediction>,
    recognizedDishId: String,
    aiMacros: MacroEstimate?,
    aiMacroBusy: Boolean,
    aiMacroStatus: String,
    editorError: String,
    deleteConfirm: String,
    onDismiss: () -> Unit,
    onStartCamera: () -> Unit,
    onStartGallery: () -> Unit,
    onStartBarcodeCamera: () -> Unit,
    onBarcodeChange: (String) -> Unit,
    onLookupBarcode: () -> Unit,
    onSelectPresetDish: (FoodDishInfo) -> Unit,
    onSelectCustomPrediction: (Food101Classifier.Prediction) -> Unit,
    onNameChange: (String) -> Unit,
    onGroupChange: (String) -> Unit,
    onEstimateMacros: (FoodDishInfo?, String) -> Unit,
    onPortionChange: (String) -> Unit,
    onDeleteClick: (String) -> Unit,
    onSaveMeal: (item: JSONObject, oldPhoto: String?) -> Unit,
) {
    val dish = FoodDatabase.getDish(recognizedDishId)
    val ai = aiMacros
    val barcodeValues = barcodeNutrition
    val barcodeNutritionMissing = fromBarcode && barcodeValues == null
    val per100kcal = when {
        barcodeValues != null -> barcodeValues.kcal
        ai != null && ai.portionGrams > 0 -> ai.calories / ai.portionGrams * 100.0
        else -> dish?.kcalPer100g ?: 0.0
    }
    val per100protein = when {
        barcodeValues != null -> barcodeValues.protein
        ai != null && ai.portionGrams > 0 -> ai.protein / ai.portionGrams * 100.0
        else -> dish?.proteinPer100g ?: 0.0
    }
    val per100carbs = when {
        barcodeValues != null -> barcodeValues.carbs
        ai != null && ai.portionGrams > 0 -> ai.carbs / ai.portionGrams * 100.0
        else -> dish?.carbsPer100g ?: 0.0
    }
    val per100fat = when {
        barcodeValues != null -> barcodeValues.fat
        ai != null && ai.portionGrams > 0 -> ai.fat / ai.portionGrams * 100.0
        else -> dish?.fatPer100g ?: 0.0
    }

    val serving = numeric(portion) ?: ai?.portionGrams
    val hasNutritionSource = barcodeValues != null || ai != null || dish != null
    val calculatedTotals = if (hasNutritionSource && !barcodeNutritionMissing && serving != null && serving > 0) {
        runCatching {
            NutritionMath.totalsForLabel(per100kcal, per100protein, per100carbs, per100fat, serving)
        }.getOrNull()
    } else null

    val intelligentScore: NutritionalScoreResult? = remember(calculatedTotals, serving, recognizedDishId, aiMacros) {
        if (calculatedTotals != null && serving != null && serving > 0) {
            FoodDatabase.calculateIntelligentScore(
                kcal = calculatedTotals.kcal,
                protein = calculatedTotals.protein,
                carbs = calculatedTotals.carbs,
                fat = calculatedTotals.fat,
                portionGrams = serving,
                baseScore = dish?.healthScore
            )
        } else null
    }

    val validDate = InputValidation.isValidDate(date)
    val formValid = name.isNotBlank() && validDate

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            Modifier.fillMaxWidth().imePadding().navigationBarsPadding()
                .padding(horizontal = 20.dp).padding(bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                if (editing == null) tr("AI Food Scanner") else tr("Edit Meal"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Photo Preview
                val bitmap = foodPhotoAsync(photoFile, 700)
                if (bitmap != null) {
                    Image(
                        bitmap.asImageBitmap(), "Meal photo",
                        Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                // Photo Action Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onStartCamera, Modifier.weight(1f)) {
                        Icon(Icons.Rounded.CameraAlt, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Camera AI"))
                    }
                    OutlinedButton(onClick = onStartGallery, Modifier.weight(1f)) {
                        Icon(Icons.Rounded.PhotoLibrary, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Gallery"))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onStartBarcodeCamera,
                        enabled = !barcodeBusy,
                    ) {
                        Icon(Icons.Rounded.QrCodeScanner, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (barcodeBusy) tr("Scanning…") else tr("Scan barcode"))
                    }
                    FormField(
                        "Barcode",
                        barcode,
                        onBarcodeChange,
                        Modifier.weight(1f),
                    )
                    Button(
                        onClick = onLookupBarcode,
                        enabled = !barcodeBusy && FoodProductLookup.validBarcode(barcode),
                    ) { Text(tr("Look up")) }
                }
                if (barcodeStatus.isNotBlank()) {
                    Text(barcodeStatus, color = Mist, style = MaterialTheme.typography.bodySmall)
                }

                if (aiRunning) {
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = Ice)
                }

                if (aiStatusMessage.isNotBlank()) {
                    FrostCard(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = Ice, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(aiStatusMessage, style = MaterialTheme.typography.bodySmall, color = Ice)
                        }
                    }
                }

                // AI Dish Suggestions Chips
                if (aiPredictions.isNotEmpty()) {
                    Text(tr("AI suggestions (tap to change):"), style = MaterialTheme.typography.labelMedium, color = Mist)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(aiPredictions) { pred ->
                            val d = FoodDatabase.getDish(pred.label)
                            FilterChip(
                                selected = recognizedDishId == pred.label.replace(' ', '_'),
                                onClick = {
                                    if (d != null) onSelectPresetDish(d)
                                    else onSelectCustomPrediction(pred)
                                },
                                label = { Text("${pred.label} (${(pred.confidence * 100).roundToInt()}%)") }
                            )
                        }
                    }
                }

                FormField("Meal name", name, onNameChange)
                Chips(listOf("Breakfast", "Lunch", "Dinner", "Snack"), group, onGroupChange)

                HorizontalDivider()

                Text(tr("Nutrition"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

                if (dish != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallStat("DISH", dish.displayName, Modifier.weight(1f), Ice)
                        SmallStat("PER 100G", "${per100kcal.roundToInt()} kcal", Modifier.weight(1f), Mint)
                    }
                }

                OutlinedButton(
                    onClick = { onEstimateMacros(dish, name) },
                    enabled = !aiMacroBusy && name.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(if (aiMacroBusy) tr("Estimating macros…") else tr("Estimate macros with AI"))
                }
                if (aiMacroBusy) LinearProgressIndicator(Modifier.fillMaxWidth(), color = Ice)
                if (aiMacroStatus.isNotBlank()) {
                    Text(aiMacroStatus, color = Ice, style = MaterialTheme.typography.bodySmall)
                }
                if (ai != null) {
                    Text(
                        "${tr("Macro source")}: ${ai.source}",
                        color = Mint,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                FormField("Portion (grams)", portion, onPortionChange, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))

                // Calculated Result & Intelligent Score Card
                FrostCard(Modifier.fillMaxWidth(), highlighted = calculatedTotals != null) {
                    if (calculatedTotals != null && intelligentScore != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Eyebrow("FOOD SCORE & GRADE")
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "${intelligentScore.score} / 100",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Ice
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (intelligentScore.score >= 75) Mint.copy(alpha = 0.25f) else Ice.copy(alpha = 0.25f)
                                    ) {
                                        Text(
                                            " ${tr("Grade")} ${intelligentScore.grade} ",
                                            color = if (intelligentScore.score >= 75) Mint else Ice,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(4.dp)
                                        )
                                    }
                                }
                                Text(
                                    "${intelligentScore.calorieLevel} · ${intelligentScore.proteinQuality}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Mist
                                )
                                Text(
                                    intelligentScore.feedback,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                        HorizontalDivider(color = GlassLight)
                        Text("${calculatedTotals.kcal.roundToInt()} kcal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SmallStat("PROTEIN", "${formatFoodNumber(calculatedTotals.protein)} g", Modifier.weight(1f), Mint)
                            SmallStat("CARBS", "${formatFoodNumber(calculatedTotals.carbs)} g", Modifier.weight(1f), Ice)
                            SmallStat("FAT", "${formatFoodNumber(calculatedTotals.fat)} g", Modifier.weight(1f), Lavender)
                        }
                    } else {
                        Text(
                            tr("No verified nutrition source is selected. You can still save this meal without nutrition values."),
                            color = Mist,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                editing?.let { currentEditing ->
                    val editId = currentEditing.optString("id")
                    TextButton(onClick = { onDeleteClick(editId) }) {
                        Text(
                            if (deleteConfirm == editId) tr("Confirm delete meal") else tr("Delete meal"),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (editorError.isNotBlank()) {
                Text(
                    editorError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text(tr("Cancel"))
                }
                Button(
                    enabled = formValid,
                    onClick = {
                        val oldPhoto = editing?.optString("photo")
                        val totals = calculatedTotals
                        val scoreRes = intelligentScore
                        val item = LocalStore.obj(
                            "id" to (editing?.optString("id") ?: LocalStore.freshId()),
                            "date" to date,
                            "meal" to group,
                            "name" to name.trim(),
                            "photo" to photo,
                            "portion" to portion.trim(),
                            "notes" to notes.trim(),
                            "kcal" to (totals?.kcal ?: JSONObject.NULL),
                            "protein" to (totals?.protein ?: JSONObject.NULL),
                            "carbs" to (totals?.carbs ?: JSONObject.NULL),
                            "fat" to (totals?.fat ?: JSONObject.NULL),
                            "nutritionKnown" to (totals != null),
                            "foodScore" to (scoreRes?.score ?: 0),
                            "foodGrade" to (scoreRes?.grade ?: ""),
                            "dishId" to recognizedDishId,
                            "portionGrams" to if (totals != null) portion else JSONObject.NULL,
                            "per100kcal" to if (totals != null) per100kcal.toString() else JSONObject.NULL,
                            "per100protein" to if (totals != null) per100protein.toString() else JSONObject.NULL,
                            "per100carbs" to if (totals != null) per100carbs.toString() else JSONObject.NULL,
                            "per100fat" to if (totals != null) per100fat.toString() else JSONObject.NULL,
                            "barcode" to barcode,
                            "nutritionSource" to if (totals == null) "unverified"
                                else if (fromBarcode && barcodeNutrition != null) "openfoodfacts"
                                else if (aiMacros != null) "macro_model"
                                else if (recognizedDishId.isNotBlank()) "ai_food101"
                                else "label",
                            "macroSource" to (
                                aiMacros?.source
                                    ?: if (barcodeNutrition != null) "Open Food Facts"
                                    else if (recognizedDishId.isNotBlank()) "FoodDatabase"
                                    else ""
                                )
                        )
                        onSaveMeal(item, oldPhoto)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(tr("Save meal"))
                }
            }
        }
    }
}

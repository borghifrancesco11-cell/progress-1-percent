package com.progressone.nativeapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.FoodProductLookup
import com.progressone.nativeapp.data.InputValidation
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.NutritionMath
import com.progressone.nativeapp.data.ProductNutrition
import com.progressone.nativeapp.foodvision.Food101Classifier
import com.progressone.nativeapp.foodvision.FoodDatabase
import com.progressone.nativeapp.foodvision.FoodDishInfo
import com.progressone.nativeapp.foodvision.ItalianFoodCatalog
import com.progressone.nativeapp.foodvision.ItalianFoodItem
import com.progressone.nativeapp.foodvision.MacroEstimate
import com.progressone.nativeapp.foodvision.NutritionalScoreResult
import org.json.JSONObject
import java.io.File
import kotlin.math.roundToInt

private sealed interface FoodSearchResult {
    val key: String
    val displayName: String
    val kcalPer100g: Double
    val servingGrams: Int
    val servingLabel: String

    data class Italian(
        val item: ItalianFoodItem,
        override val displayName: String,
        override val servingLabel: String,
    ) : FoodSearchResult {
        override val key: String get() = "it:${item.id}"
        override val kcalPer100g: Double get() = item.kcalPer100g
        override val servingGrams: Int get() = item.defaultServingGrams.roundToInt()
    }

    data class Global(
        val dish: FoodDishInfo,
    ) : FoodSearchResult {
        override val key: String get() = "global:${dish.id}"
        override val displayName: String get() = dish.displayName
        override val kcalPer100g: Double get() = dish.kcalPer100g
        override val servingGrams: Int get() = dish.defaultServingGrams.roundToInt()
        override val servingLabel: String get() = ""
    }
}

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
    italianCatalog: List<ItalianFoodItem> = emptyList(),
    selectedItalianFood: ItalianFoodItem? = null,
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
    onSelectItalianFood: (ItalianFoodItem) -> Unit = {},
    onSelectCustomPrediction: (Food101Classifier.Prediction) -> Unit,
    onNameChange: (String) -> Unit,
    onGroupChange: (String) -> Unit,
    onEstimateMacros: (FoodDishInfo?, String) -> Unit,
    onPortionChange: (String) -> Unit,
    onDeleteClick: (String) -> Unit,
    onSaveMeal: (item: JSONObject, oldPhoto: String?) -> Unit,
) {
    val language = LocalAppLanguage.current
    var searchQuery by remember { mutableStateOf("") }

    val resolvedItalianItem = selectedItalianFood ?: remember(italianCatalog, recognizedDishId, editing) {
        if (recognizedDishId.isBlank()) {
            null
        } else if (
            editing?.optString("nutritionSource") == "italian_catalog" ||
            FoodDatabase.getDish(recognizedDishId) == null
        ) {
            ItalianFoodCatalog.findById(italianCatalog, recognizedDishId)
        } else {
            null
        }
    }
    val dish = remember(recognizedDishId, resolvedItalianItem, language) {
        resolvedItalianItem?.let { ItalianFoodCatalog.toFoodDishInfo(it, language) }
            ?: FoodDatabase.getDish(recognizedDishId)
    }

    val searchResults = remember(searchQuery, italianCatalog, language) {
        if (searchQuery.isBlank()) {
            emptyList()
        } else {
            val isItalian = language.equals("it", ignoreCase = true)
            val italianHits = ItalianFoodCatalog.search(italianCatalog, searchQuery, limit = 8)
            val seenNames = HashSet<String>(italianHits.size * 2)
            val combined = ArrayList<FoodSearchResult>(10)
            for (item in italianHits) {
                val displayName = if (isItalian) {
                    item.nameIt.ifBlank { item.nameEn }
                } else {
                    item.nameEn.ifBlank { item.nameIt }
                }
                val servingLabel = if (isItalian) {
                    item.servingLabelIt.ifBlank { item.servingLabelEn }
                } else {
                    item.servingLabelEn.ifBlank { item.servingLabelIt }
                }
                seenNames.add(ItalianFoodCatalog.normalize(item.nameIt))
                seenNames.add(ItalianFoodCatalog.normalize(item.nameEn))
                combined.add(FoodSearchResult.Italian(item, displayName, servingLabel))
            }
            val globalHits = ItalianFoodCatalog.searchGlobalDishes(FoodDatabase.allDishes(), searchQuery, limit = 6)
            for (globalDish in globalHits) {
                if (combined.size >= 10) break
                if (ItalianFoodCatalog.normalize(globalDish.displayName) in seenNames) continue
                combined.add(FoodSearchResult.Global(globalDish))
            }
            combined
        }
    }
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

    val intelligentScore: NutritionalScoreResult? = remember(calculatedTotals, serving, dish, aiMacros) {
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

                // Offline Food Catalog & Global Dishes Search
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.take(80) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(tr("Search Italian & global foods")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = if (searchQuery.isNotBlank()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = tr("Clear"))
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                if (searchQuery.isNotBlank()) {
                    if (searchResults.isEmpty()) {
                        Text(
                            tr("No matching foods found"),
                            color = Mist,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    } else {
                        FrostCard(Modifier.fillMaxWidth()) {
                            searchResults.forEachIndexed { index, result ->
                                if (index > 0) {
                                    HorizontalDivider(color = GlassLight)
                                }
                                val servingText = if (result.servingLabel.isNotBlank()) {
                                    "${result.servingLabel} (${result.servingGrams}g)"
                                } else {
                                    "${tr("Standard serving")} (${result.servingGrams}g)"
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            when (result) {
                                                is FoodSearchResult.Italian -> onSelectItalianFood(result.item)
                                                is FoodSearchResult.Global -> {
                                                    onSelectPresetDish(result.dish)
                                                    if (result.dish.defaultServingGrams > 0) {
                                                        onPortionChange(result.dish.defaultServingGrams.roundToInt().toString())
                                                    }
                                                }
                                            }
                                            searchQuery = ""
                                        }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            result.displayName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            servingText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Mist,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            "${result.kcalPer100g.roundToInt()} kcal",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Mint,
                                        )
                                        Text(
                                            "/ 100g",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Mist,
                                        )
                                    }
                                }
                            }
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
                    if (resolvedItalianItem != null) {
                        val servingHint = if (language.equals("it", ignoreCase = true)) {
                            resolvedItalianItem.servingLabelIt.ifBlank { resolvedItalianItem.servingLabelEn }
                        } else {
                            resolvedItalianItem.servingLabelEn.ifBlank { resolvedItalianItem.servingLabelIt }
                        }
                        if (servingHint.isNotBlank()) {
                            Text(
                                "${tr("Standard serving")}: $servingHint (${resolvedItalianItem.defaultServingGrams.roundToInt()}g)",
                                color = Mist,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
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

                // Quick portion preset chips
                val defaultServingGrams = dish?.defaultServingGrams?.roundToInt()?.takeIf { it > 0 }
                val currentPortionGrams = numeric(portion)?.roundToInt()
                val standardPresetGrams = listOf(50, 100, 150, 200)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        tr("Quick portions"),
                        style = MaterialTheme.typography.labelMedium,
                        color = Mist,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (defaultServingGrams != null) {
                            item(key = "default_$defaultServingGrams") {
                                FilterChip(
                                    selected = currentPortionGrams == defaultServingGrams,
                                    onClick = { onPortionChange(defaultServingGrams.toString()) },
                                    label = { Text("${tr("Standard serving")} (${defaultServingGrams}g)") },
                                )
                            }
                        }
                        items(standardPresetGrams.filter { it != defaultServingGrams }, key = { "preset_$it" }) { grams ->
                            FilterChip(
                                selected = currentPortionGrams == grams,
                                onClick = { onPortionChange(grams.toString()) },
                                label = { Text("${grams}g") },
                            )
                        }
                    }
                }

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
                                else if (resolvedItalianItem != null) "italian_catalog"
                                else if (recognizedDishId.isNotBlank()) "ai_food101"
                                else "label",
                            "macroSource" to (
                                aiMacros?.source
                                    ?: if (barcodeNutrition != null) "Open Food Facts"
                                    else if (resolvedItalianItem != null) "ItalianFoodCatalog"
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

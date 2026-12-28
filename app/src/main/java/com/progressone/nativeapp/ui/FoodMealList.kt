package com.progressone.nativeapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.InputValidation
import org.json.JSONObject
import java.io.File
import kotlin.math.roundToInt

@Composable
internal fun FoodSummaryCard(
    date: String,
    onDateChange: (String) -> Unit,
    dayAverageScore: Int?,
    dayAverageGrade: String?,
    totalKcal: Double,
    totalProtein: Double,
    totalCarbs: Double,
    totalFat: Double,
    targetKcal: Double,
    targetProtein: Double,
    targetCarbs: Double,
    targetFat: Double,
    aiModelState: String,
    onEditTargets: () -> Unit,
    onQuickPhotoCamera: () -> Unit,
    onQuickGallery: () -> Unit,
    onManualEntry: () -> Unit,
) {
    FrostCard(Modifier.fillMaxWidth(), highlighted = true) {
        FormField("Date (YYYY-MM-DD)", date, { onDateChange(it.take(10)) })
        if (!InputValidation.isValidDate(date)) {
            Text(
                "Enter a real date between ${InputValidation.MIN_VALID_YEAR} and ${InputValidation.MAX_VALID_YEAR}.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Eyebrow("DAILY DIET SCORE", Mint)
                Text(
                    dayAverageScore?.let { "$it / 100" } ?: "—",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = Ice
                )
                Text(
                    dayAverageGrade?.let { "${tr("Grade")} $it · ${tr("Based on meals recorded today")}" }
                        ?: tr("Log your first meal to view today's diet score"),
                    color = Mist,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (dayAverageScore != null) {
                ProgressRing(dayAverageScore / 100f, Modifier.size(96.dp))
            }
        }

        HorizontalDivider(color = GlassLight)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallStat("KCAL", "${totalKcal.roundToInt()}", Modifier.weight(1f))
            SmallStat("PROTEIN", "${formatFoodNumber(totalProtein)} g", Modifier.weight(1f), Mint)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallStat("CARBS", "${formatFoodNumber(totalCarbs)} g", Modifier.weight(1f), Ice)
            SmallStat("FAT", "${formatFoodNumber(totalFat)} g", Modifier.weight(1f), Lavender)
        }

        HorizontalDivider(color = GlassLight)
        Text(
            "${tr("Target")}: ${targetKcal.roundToInt()} kcal · P ${targetProtein.roundToInt()} g · C ${targetCarbs.roundToInt()} g · F ${targetFat.roundToInt()} g",
            color = Mist,
            style = MaterialTheme.typography.bodySmall
        )
        LinearProgressIndicator(
            progress = { (totalKcal / targetKcal).toFloat().coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(7.dp),
            color = if (totalKcal <= targetKcal) Mint else Lavender
        )
        TextButton(onClick = onEditTargets) { Text(tr("Edit targets")) }

        Button(onClick = onQuickPhotoCamera, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Rounded.CameraAlt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
                if (aiModelState == "preparing") tr("Snap meal photo (AI loading…)")
                else tr("Snap meal photo (AI)")
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onQuickGallery, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Gallery AI"))
            }
            OutlinedButton(onClick = onManualEntry, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Manual / Barcode"))
            }
        }
    }
}

@Composable
internal fun FoodEmptyMealState(onAddMeal: () -> Unit) {
    EmptyPanel("No meals yet", "Log a meal with photo, barcode or manual entry.") {
        onAddMeal()
    }
}

@Composable
internal fun FoodMealCard(
    meal: JSONObject,
    photoFile: File?,
    onClick: () -> Unit,
) {
    val score = meal.optInt("foodScore", 0)
    val grade = meal.optString("foodGrade", "")
    val kcalVal = meal.optDouble("kcal", 0.0)
    val portionGrams = meal.optString("portionGrams", "")
    val portionText = if (portionGrams.isNotBlank()) " ${portionGrams}g" else ""

    FrostCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val bitmap = foodPhotoAsync(photoFile, 320)
            if (bitmap != null) {
                Image(
                    bitmap.asImageBitmap(), "Meal photo",
                    Modifier.size(72.dp).clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GlassLight,
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Restaurant, null, Modifier.size(34.dp), tint = Ice)
                    }
                }
            }

            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Eyebrow(meal.optString("meal", "Meal"))
                    val source = meal.optString("nutritionSource")
                    if (source == "ai_food101" || source == "macro_model") {
                        Spacer(Modifier.width(6.dp))
                        Surface(shape = RoundedCornerShape(4.dp), color = Mint.copy(alpha = 0.2f)) {
                            Text(
                                if (source == "macro_model") " MACRO AI " else " VISION AI ",
                                style = MaterialTheme.typography.labelSmall,
                                color = Mint,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    meal.optString("name", tr("Meal")),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "${kcalVal.roundToInt()} kcal$portionText · P: ${formatFoodNumber(meal.optDouble("protein", 0.0))}g · C: ${formatFoodNumber(meal.optDouble("carbs", 0.0))}g · F: ${formatFoodNumber(meal.optDouble("fat", 0.0))}g",
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist
                )
            }

            if (score > 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (score >= 80) Mint.copy(alpha = 0.25f) else if (score >= 60) Ice.copy(alpha = 0.25f) else Lavender.copy(alpha = 0.25f)
                    ) {
                        Text(
                            grade.ifBlank { "$score" },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (score >= 80) Mint else if (score >= 60) Ice else Lavender
                        )
                    }
                    Text("$score ${tr("pts")}", style = MaterialTheme.typography.labelSmall, color = Mist)
                }
            } else {
                Icon(Icons.Rounded.ChevronRight, null, tint = Mist)
            }
        }
    }
}

internal fun LazyListScope.foodMealList(
    dayMeals: List<JSONObject>,
    photoFileFor: (String) -> File?,
    onAddMeal: () -> Unit,
    onSelectMeal: (JSONObject) -> Unit,
) {
    if (dayMeals.isEmpty()) {
        item {
            FoodEmptyMealState(onAddMeal = onAddMeal)
        }
    }

    items(dayMeals, key = { it.optString("id") }) { meal ->
        FoodMealCard(
            meal = meal,
            photoFile = photoFileFor(meal.optString("photo")),
            onClick = { onSelectMeal(meal) },
        )
    }
}

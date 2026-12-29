package com.progressone.nativeapp.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.HealthConnectSync
import com.progressone.nativeapp.data.SleepUtils
import com.progressone.nativeapp.ui.*
import java.time.LocalDate
import kotlin.math.roundToInt

/** Pure JVM model powering the unified Body Pulse Strip on TodayScreen. */
data class BodyPulseModel(
    val showNutrition: Boolean,
    val showTraining: Boolean,
    val showRecovery: Boolean,
    val todayKcal: Int,
    val targetKcal: Int,
    val trainedToday: Boolean,
    val workoutName: String,
    val workoutMinutes: Int,
    val weeklyWorkouts: Int,
    val sleepMinutes: Int?,
    val sleepScore: Int?,
    val watchSynced: Boolean
) {
    val isVisible: Boolean get() = showNutrition || showTraining || showRecovery
    val nutritionProgress: Float
        get() = if (targetKcal > 0) (todayKcal.toFloat() / targetKcal).coerceIn(0f, 1f) else 0f
}

fun buildBodyPulseModel(
    snapshot: AppSnapshot,
    enabledModules: Set<String>,
    date: String,
    foodTargetKcal: Double = 2200.0,
    sleepTargetHours: Double = 8.0
): BodyPulseModel {
    val todayMeals = snapshot.foods.filter { it.optString("date") == date }
    val kcal = todayMeals.sumOf { it.optDouble("kcal", 0.0) }.roundToInt()

    val todayWorkout = snapshot.gymWorkouts.firstOrNull { it.optString("date") == date }
    val weekStart = runCatching { LocalDate.parse(date).minusDays(6).toString() }.getOrDefault(date)
    val weeklyWorkouts = snapshot.gymWorkouts.count {
        val d = it.optString("date")
        d in weekStart..date
    }

    val todaySleep = snapshot.sleeps.firstOrNull { it.optString("date") == date }
    val watchSynced = snapshot.biometrics.any { it.optString("date") == date } ||
        (todaySleep != null && HealthConnectSync.isWatchEntry(todaySleep))

    return BodyPulseModel(
        showNutrition = "food" in enabledModules,
        showTraining = "gym" in enabledModules,
        showRecovery = "sleep" in enabledModules,
        todayKcal = kcal,
        targetKcal = foodTargetKcal.roundToInt().coerceAtLeast(1),
        trainedToday = todayWorkout != null,
        workoutName = todayWorkout?.optString("name").orEmpty(),
        workoutMinutes = todayWorkout?.optInt("duration", 0) ?: 0,
        weeklyWorkouts = weeklyWorkouts,
        sleepMinutes = todaySleep?.optInt("minutes", 0),
        sleepScore = todaySleep?.let { SleepUtils.score(it, sleepTargetHours) },
        watchSynced = watchSynced
    )
}

/** Block 3 of Today Cockpit: single calm horizontal strip merging Nutrition, Training & Recovery. */
@Composable
internal fun TodayBodyStrip(
    model: BodyPulseModel,
    onOpenTab: (BodyTab) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!model.isVisible) return
    val columns = buildList<@Composable RowScope.() -> Unit> {
        if (model.showNutrition) add {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(RadiusSm))
                    .clickable { onOpenTab(BodyTab.NUTRITION) }
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Eyebrow("NUTRITION", Mist)
                Text(
                    "${model.todayKcal}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    "/ ${model.targetKcal} kcal",
                    style = MaterialTheme.typography.labelSmall,
                    color = Mist,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(GlassLight)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(model.nutritionProgress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(2.dp))
                            .background(Ice)
                    )
                }
            }
        }
        if (model.showTraining) add {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(RadiusSm))
                    .clickable { onOpenTab(BodyTab.TRAINING) }
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Eyebrow("TRAINING", Mist)
                Text(
                    if (model.trainedToday) "${model.workoutMinutes}m ✓" else "${model.weeklyWorkouts}/wk",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (model.trainedToday) Mint else MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    if (model.trainedToday) model.workoutName.ifBlank { tr("Done today") } else tr("Ready to train"),
                    style = MaterialTheme.typography.labelSmall,
                    color = Mist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (model.showRecovery) add {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(RadiusSm))
                    .clickable { onOpenTab(BodyTab.SLEEP) }
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Eyebrow("RECOVERY", Mist)
                    if (model.watchSynced) {
                        Icon(Icons.Rounded.Watch, contentDescription = null, tint = Mint, modifier = Modifier.size(12.dp))
                    }
                }
                Text(
                    model.sleepMinutes?.let { "${it / 60}h ${it % 60}m" } ?: "—",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    model.sleepScore?.let { "$it% ${tr("score")}" } ?: tr("Log sleep"),
                    style = MaterialTheme.typography.labelSmall,
                    color = if ((model.sleepScore ?: 0) >= 75) Mint else Mist,
                    maxLines = 1
                )
            }
        }
    }

    FrostCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            columns.forEachIndexed { idx, col ->
                if (idx > 0) {
                    VerticalDivider(
                        modifier = Modifier.height(62.dp),
                        thickness = 1.dp,
                        color = OutlineSubtle
                    )
                }
                col()
            }
        }
    }
}

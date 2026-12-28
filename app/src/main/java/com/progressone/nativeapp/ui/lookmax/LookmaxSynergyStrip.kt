package com.progressone.nativeapp.ui.lookmax

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.SleepUtils
import com.progressone.nativeapp.ui.*
import java.time.LocalDate
import kotlin.math.roundToInt

/** Read-only live links to enabled modules that naturally support personal care & appearance. */
@Composable
internal fun LookmaxSynergyStrip(
    snapshot: AppSnapshot,
    enabledModules: Set<String>,
    todayIso: String,
    onOpen: (String) -> Unit,
) {
    val weekStart = LocalDate.parse(todayIso).minusDays(6).toString()
    val chips = buildList {
        if ("sleep" in enabledModules) {
            val todaySleep = snapshot.sleeps.firstOrNull { it.optString("date") == todayIso }
            val label = if (todaySleep != null) {
                "${tr("Sleep")} ${SleepUtils.formatDuration(todaySleep.optInt("minutes"))}"
            } else tr("Log sleep")
            add(Triple(Icons.Rounded.Bedtime, label, "sleep") to (todaySleep != null))
        }
        if ("gym" in enabledModules) {
            val trainedToday = snapshot.gymWorkouts.any { it.optString("date") == todayIso }
            val weekCount = snapshot.gymWorkouts.count { it.optString("date") >= weekStart }
            val label = if (trainedToday) tr("Trained today") else trf("%d× wk", weekCount)
            add(Triple(Icons.Rounded.FitnessCenter, label, "gym") to trainedToday)
        }
        if ("food" in enabledModules) {
            val meals = snapshot.foods.filter { it.optString("date") == todayIso }
            val kcal = meals.sumOf { it.optDouble("kcal", 0.0) }.roundToInt()
            val label = when {
                kcal > 0 -> "$kcal kcal"
                meals.isNotEmpty() -> trf("%d meals", meals.size)
                else -> tr("Log meal")
            }
            add(Triple(Icons.Rounded.Restaurant, label, "food") to meals.isNotEmpty())
        }
        if ("wardrobe" in enabledModules) {
            val wornToday = snapshot.wears.any { it.optString("date") == todayIso }
            val label = if (wornToday) tr("Outfit logged") else tr("Pick outfit")
            add(Triple(Icons.Rounded.Checkroom, label, "wardrobe") to wornToday)
        }
    }
    if (chips.isEmpty()) return

    Column(verticalArrangement = Arrangement.spacedBy(SpaceXs)) {
        Eyebrow("CONNECTED TODAY", Mist)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(SpaceSm)) {
            items(chips.size) { index ->
                val (triple, active) = chips[index]
                val (icon, label, route) = triple
                Surface(
                    onClick = { onOpen(route) },
                    shape = RoundedCornerShape(RadiusSm),
                    color = if (active) Mint.copy(alpha = 0.14f) else GlassLight,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = if (active) Mint else Mist,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) Mint else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

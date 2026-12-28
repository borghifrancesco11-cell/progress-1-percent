package com.progressone.nativeapp.ui.today

import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.ProgressBreakdown
import com.progressone.nativeapp.ui.*
import kotlin.math.roundToInt

private val moduleDisplayNames = mapOf(
    "track" to "Tracker",
    "tasks" to "Tasks",
    "food" to "Food",
    "gym" to "Gym",
    "sleep" to "Sleep",
    "challenges" to "Challenges",
    "social" to "Social",
    "school" to "School",
    "money" to "Money",
)

/** Block 1 of Home: hero score ring, display numeral, streak and tap-to-expand module weights. */
@Composable
internal fun TodayHeroCard(
    dailyBreakdown: ProgressBreakdown,
    dailyStreak: Int,
    goalsTodayDone: Int,
    goalsTodayTotal: Int,
    todayTasksLeft: Int,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    var showBreakdown by remember { mutableStateOf(false) }
    val animatedScore by animateIntAsState(
        targetValue = dailyBreakdown.score,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 450),
        label = "daily-score"
    )
    val contributions = remember(dailyBreakdown) {
        dailyBreakdown.moduleScores.entries.map { (id, score) ->
            (moduleDisplayNames[id] ?: id.replaceFirstChar { it.uppercase() }) to score
        }
    }

    FrostCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = dailyBreakdown.moduleScores.isNotEmpty()) {
                showBreakdown = !showBreakdown
            },
        highlighted = true
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SpaceMd),
            modifier = Modifier.fillMaxWidth()
        ) {
            ProgressRing(animatedScore / 100f, Modifier.size(96.dp), sizeDp = 96.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Eyebrow(
                    if (dailyBreakdown.moduleScores.isEmpty()) "TODAY'S SCORE"
                    else if (showBreakdown) "TODAY'S SCORE · HIDE WEIGHTS"
                    else "TODAY'S SCORE · TAP FOR WEIGHTS",
                    Ice
                )
                Text(
                    "$animatedScore",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    if (contributions.isEmpty()) tr("Log one action to start today's score")
                    else contributions.joinToString(" · ") { "${tr(it.first)} ${it.second}" },
                    color = Mist,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2
                )
            }
        }
        if (showBreakdown && dailyBreakdown.moduleScores.isNotEmpty()) {
            Spacer(Modifier.height(SpaceSm))
            HorizontalDivider(color = OutlineSubtle)
            Spacer(Modifier.height(SpaceSm))
            Column(verticalArrangement = Arrangement.spacedBy(SpaceXs)) {
                dailyBreakdown.moduleScores.entries
                    .sortedByDescending { dailyBreakdown.normalizedWeights[it.key] ?: 0f }
                    .forEach { (id, score) ->
                        val weightPct = ((dailyBreakdown.normalizedWeights[id] ?: 0f) * 100f).roundToInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                tr(moduleDisplayNames[id] ?: id.replaceFirstChar { it.uppercase() }),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                "$score/100 · $weightPct% ${tr("weight")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Mist
                            )
                        }
                    }
            }
        }
        Spacer(Modifier.height(SpaceSm))
        HorizontalDivider(color = OutlineSubtle)
        Spacer(Modifier.height(SpaceSm))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            CompactMetric(
                label = tr("GOALS"),
                value = if (goalsTodayTotal == 0) "—" else "$goalsTodayDone/$goalsTodayTotal"
            )
            CompactMetric(label = tr("TASKS"), value = "$todayTasksLeft")
            CompactMetric(label = tr("STREAK"), value = "${dailyStreak}${tr("d")}")
        }
    }
}

@Composable
private fun CompactMetric(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Mist)
        Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
    }
}

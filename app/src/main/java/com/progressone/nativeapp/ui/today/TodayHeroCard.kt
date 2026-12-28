package com.progressone.nativeapp.ui.today

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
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
    "lookmax" to "Care & Look",
    "challenges" to "Challenges",
    "social" to "Social",
    "school" to "School",
    "money" to "Money",
)

/** Slim Block 1 of Home: single-numeral 76dp score ring, inline summary & tap-to-expand weights. */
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
        modifier = modifier.fillMaxWidth(),
        highlighted = true,
        onClick = if (dailyBreakdown.moduleScores.isNotEmpty()) {
            { showBreakdown = !showBreakdown }
        } else null
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SpaceMd),
            modifier = Modifier.fillMaxWidth()
        ) {
            ProgressRing(animatedScore / 100f, Modifier.size(76.dp), sizeDp = 76.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Eyebrow(
                    if (dailyBreakdown.moduleScores.isEmpty()) "TODAY'S SCORE"
                    else if (showBreakdown) "TODAY'S SCORE · HIDE WEIGHTS"
                    else "TODAY'S SCORE · TAP FOR WEIGHTS",
                    Ice
                )
                Text(
                    if (contributions.isEmpty()) tr("Log one action to start today's score")
                    else contributions.joinToString(" · ") { "${tr(it.first)} ${it.second}" },
                    color = Mist,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(SpaceMd),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InlineStat(
                        label = tr("GOALS"),
                        value = if (goalsTodayTotal == 0) "—" else "$goalsTodayDone/$goalsTodayTotal"
                    )
                    InlineStat(label = tr("TASKS"), value = "$todayTasksLeft")
                    InlineStat(label = tr("STREAK"), value = "${dailyStreak}${tr("d")}")
                }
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
    }
}

@Composable
private fun InlineStat(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Mist)
        Text(value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
    }
}

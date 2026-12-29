package com.progressone.nativeapp.ui.today

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.progressone.nativeapp.data.ProgressBreakdown
import com.progressone.nativeapp.ui.*
import kotlin.math.roundToInt

private val moduleDisplayNames = mapOf(
    "track" to "Habits",
    "tasks" to "Tasks",
    "food" to "Nutrition",
    "gym" to "Training",
    "sleep" to "Sleep",
    "knowledge" to "Knowledge",
    "challenges" to "Challenges",
    "social" to "Focus",
    "school" to "School",
    "money" to "Money",
)

/** Balanced Material 3 Hero Card: 114dp horizontal 270° split-arc ring beside date, streak & key stats. */
@Composable
internal fun TodayHeroCard(
    dateLabel: String,
    dailyBreakdown: ProgressBreakdown,
    dailyStreak: Int,
    goalsTodayDone: Int,
    goalsTodayTotal: Int,
    todayTasksLeft: Int,
    synthesisLine: String,
    reduceMotion: Boolean,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showBreakdown by remember { mutableStateOf(false) }
    val animatedScore by animateIntAsState(
        targetValue = dailyBreakdown.score,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 450),
        label = "daily-score"
    )

    HeroSurface(
        modifier = modifier.fillMaxWidth(),
        onClick = if (dailyBreakdown.moduleScores.isNotEmpty()) {
            { showBreakdown = !showBreakdown }
        } else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SpaceMd)
        ) {
            ProgressRing(
                progress = animatedScore / 100f,
                caption = "TODAY",
                sizeDp = 114.dp,
                valueTextStyle = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = AppFontFamily,
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.8).sp,
                    fontFeatureSettings = "tnum"
                )
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        dateLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Mist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(SpaceXs))
                    Surface(
                        color = AccentWash,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = Ice,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                "${dailyStreak}${tr("d")}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Ice,
                                maxLines = 1
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InlineHeroStat(
                        label = tr("HABITS"),
                        value = if (goalsTodayTotal == 0) "—" else "$goalsTodayDone/$goalsTodayTotal"
                    )
                    InlineHeroStat(
                        label = tr("TASKS"),
                        value = "$todayTasksLeft"
                    )
                }
                if (synthesisLine.isNotBlank()) {
                    Text(
                        synthesisLine,
                        style = MaterialTheme.typography.labelMedium,
                        color = Mist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (showBreakdown && dailyBreakdown.moduleScores.isNotEmpty()) {
            Spacer(Modifier.height(SpaceXs))
            SectionDivider()
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = SpaceXs)) {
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
                                "$score/100 · $weightPct%",
                                style = MaterialTheme.typography.labelSmall,
                                color = Mist
                            )
                        }
                    }
                TextButton(
                    onClick = onOpenCalendar,
                    contentPadding = PaddingValues(horizontal = 0.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(tr("Open annual calendar"), color = Ice)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Ice, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun InlineHeroStat(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Mist, maxLines = 1)
        Text(
            value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )
    }
}

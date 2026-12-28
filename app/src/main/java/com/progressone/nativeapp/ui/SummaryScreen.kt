package com.progressone.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.Metrics
import com.progressone.nativeapp.data.ProgressScore
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/** Summary tab inside ProgressHubScreen (extracted from TodayScreen.kt). */
@Composable
fun SummaryScreen(
    @Suppress("UNUSED_PARAMETER") store: LocalStore,
    snapshot: AppSnapshot,
    @Suppress("UNUSED_PARAMETER") showSchool: Boolean,
    @Suppress("UNUSED_PARAMETER") showWardrobe: Boolean,
    @Suppress("UNUSED_PARAMETER") showMoney: Boolean,
    showChallenges: Boolean,
    @Suppress("UNUSED_PARAMETER") showOutfits: Boolean,
    @Suppress("UNUSED_PARAMETER") onBack: () -> Unit
) {
    val active = snapshot.trackers.filterNot { it.optBoolean("archived") }
    val todayIso = LocalDate.now().toString()
    val todayScore = ProgressScore.dayScore(active, snapshot.logs, todayIso)
    val (todayDone, todayTotal) = Metrics.daySummary(active, snapshot.logs, todayIso)
    val week = ProgressScore.lastSeven(active, snapshot.logs)
    val weeklyAvg = if (week.isNotEmpty()) week.average().roundToInt() else 0

    val totalChallenges = snapshot.challenges.size
    val finishedChallenges = snapshot.challenges.count { it.optBoolean("finished") }
    val challengePercentage = if (totalChallenges == 0) 0 else ((finishedChallenges.toDouble() / totalChallenges) * 100).roundToInt()

    val averageGrade = Metrics.weightedAverage(snapshot.grades)
    val targetGrade = snapshot.goalGrade

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = SpaceMd),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageHeading("ANALYTICS", "Summary", "Comprehensive progress analytics & scores")
        }

        item {
            FrostCard(Modifier.fillMaxWidth(), highlighted = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Eyebrow("TODAY'S GOAL COMPLETION", Ice)
                        Text("$todayScore", color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.displaySmall)
                        Text(
                            if (todayTotal == 0) tr("No active goals due today")
                            else trf("%d of %d goals completed today", todayDone, todayTotal),
                            color = Mist,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    ProgressRing(todayScore / 100f, Modifier.size(92.dp), sizeDp = 92.dp)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SmallStat("7-DAY AVERAGE", "$weeklyAvg / 100", Modifier.weight(1f), Ice)
                if (showChallenges) {
                    SmallStat("CHALLENGES DONE", "$challengePercentage%", Modifier.weight(1f), Mint)
                }
            }
        }

        item {
            FrostCard(Modifier.fillMaxWidth()) {
                Text(tr("Last 7 Days Breakdown"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                week.forEachIndexed { index, value ->
                    val dayDate = LocalDate.now().minusDays((6 - index).toLong())
                    val daySummary = Metrics.daySummary(active, snapshot.logs, dayDate.toString())
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(
                            dayDate.format(DateTimeFormatter.ofPattern("EEE, d MMM", AppLocalization.locale)),
                            modifier = Modifier.width(96.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (index == 6) Ice else MaterialTheme.colorScheme.onBackground
                        )
                        LinearProgressIndicator(
                            progress = { value / 100f },
                            modifier = Modifier.weight(1f).height(8.dp),
                            color = if (value >= 80) Mint else Ice,
                            trackColor = GlassLight
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "$value% (${daySummary.first}/${daySummary.second})",
                            style = MaterialTheme.typography.labelSmall,
                            color = Mist
                        )
                    }
                }
            }
        }

        if (active.isNotEmpty()) {
            item {
                SectionHeading("Active Goals Status", "Current progress on your regular commitments")
            }
            items(active, key = { "sum_goal_${it.optString("id")}" }) { goal ->
                val points = ProgressScore.forGoal(goal, snapshot.logs, todayIso).roundToInt()
                val target = goal.optDouble("target", 1.0)
                val current = Metrics.progress(goal, snapshot.logs, todayIso)
                val isDone = Metrics.completion(goal, snapshot.logs, todayIso)

                FrostCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(goal.optString("name"), style = MaterialTheme.typography.titleSmall)
                            Text(
                                if (goal.optBoolean("bad")) "${tr("Avoid habit")}: ${if (isDone) tr("Kept clean today") else tr("Not yet marked")}"
                                else "${tr("Progress")}: ${"%.1f".format(AppLocalization.locale, current).removeSuffix(".0")} / ${"%.1f".format(AppLocalization.locale, target).removeSuffix(".0")}",
                                color = Mist,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(RadiusSm),
                            color = if (isDone) Mint.copy(alpha = 0.16f) else GlassLight
                        ) {
                            Text(
                                "$points ${tr("pts")}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                color = if (isDone) Mint else Ice,
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        if (showChallenges && snapshot.challenges.isNotEmpty()) {
            item {
                SectionHeading("Challenges Overview", trf("%d of %d completed (%d%%)", finishedChallenges, totalChallenges, challengePercentage))
            }
            item {
                FrostCard(Modifier.fillMaxWidth()) {
                    LinearProgressIndicator(
                        progress = { if (totalChallenges == 0) 0f else finishedChallenges.toFloat() / totalChallenges },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = Mint,
                        trackColor = GlassLight
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        trf("%d completed, %d ongoing", finishedChallenges, snapshot.challenges.size - finishedChallenges),
                        style = MaterialTheme.typography.bodySmall,
                        color = Mist
                    )
                }
            }
        }

        if (showSchool && snapshot.subjects.isNotEmpty()) {
            item {
                SectionHeading("Academic Overview", "Weighted grades & target status")
            }
            item {
                FrostCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("Current Average"), color = Mist, style = MaterialTheme.typography.labelSmall)
                            Text(
                                averageGrade?.let { "%.2f".format(AppLocalization.locale, it) } ?: "—",
                                color = Lavender,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(tr("Target"), color = Mist, style = MaterialTheme.typography.labelSmall)
                            Text(
                                "%.1f".format(AppLocalization.locale, targetGrade),
                                color = Ice,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

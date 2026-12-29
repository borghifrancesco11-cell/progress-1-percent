package com.progressone.nativeapp.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.Metrics
import com.progressone.nativeapp.data.TaskActions
import com.progressone.nativeapp.data.TaskHistory
import com.progressone.nativeapp.data.TrackActions
import com.progressone.nativeapp.ui.*
import org.json.JSONObject

private data class StarterHabit(
    val label: String,
    val type: String = "habit",
    val target: Double = 1.0,
    val unit: String = ""
)

private val starterHabits = listOf(
    StarterHabit("Drink 2L water", type = "counter", target = 8.0, unit = "glasses"),
    StarterHabit("20 min reading", type = "habit", target = 1.0),
    StarterHabit("10k steps", type = "habit", target = 1.0)
)

/**
 * Block 2 of Today Cockpit: Interactive Daily Rhythm card.
 * Up to 4 due habits + 3 due/overdue tasks with live 1-tap check-in directly on Today.
 * On Day 1 (zero habits & zero tasks), shows 3 one-tap starter habit chips.
 */
@Composable
internal fun TodayRhythmCard(
    store: LocalStore,
    habits: List<JSONObject>,
    logs: List<LocalStore.Entry>,
    tasks: List<JSONObject>,
    todayIso: String,
    onManageHabits: () -> Unit,
    onOpenTasks: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeDueHabits = habits
        .filterNot { it.optBoolean("archived") }
        .filter { Metrics.due(it, todayIso) }
        .take(4)

    val actionTasks = tasks
        .filter { task ->
            val overdue = TaskHistory.isOverdue(task, todayIso)
            val dueToday = TaskHistory.dueDate(task)?.toString() == todayIso
            overdue || dueToday
        }
        .sortedWith(
            compareBy<JSONObject> { it.optBoolean("done") }
                .thenByDescending { TaskHistory.isOverdue(it, todayIso) }
        )
        .take(3)

    val isEmptyDayOne = activeDueHabits.isEmpty() && actionTasks.isEmpty()

    FrostCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Eyebrow("TODAY'S RHYTHM", Ice)
            TextButton(
                onClick = if (activeDueHabits.isNotEmpty() || isEmptyDayOne) onManageHabits else onOpenTasks,
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.heightIn(min = 36.dp)
            ) {
                Text(tr("Manage"), style = MaterialTheme.typography.labelMedium, color = Ice)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Ice, modifier = Modifier.size(14.dp))
            }
        }

        if (isEmptyDayOne) {
            Text(
                tr("Tap a starter habit to build your daily rhythm immediately."),
                style = MaterialTheme.typography.bodySmall,
                color = Mist
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(SpaceSm)) {
                items(starterHabits) { starter ->
                    val shape = RoundedCornerShape(RadiusLg)
                    Row(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(shape)
                            .background(AccentWash)
                            .border(1.dp, Ice.copy(alpha = 0.45f), shape)
                            .clickable {
                                TrackActions.createStarterHabit(
                                    store = store,
                                    name = starter.label,
                                    type = starter.type,
                                    target = starter.target,
                                    unit = starter.unit
                                )
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = Ice, modifier = Modifier.size(15.dp))
                        Text(tr(starter.label), style = MaterialTheme.typography.labelMedium, color = Ice, maxLines = 1)
                    }
                }
            }
            TextButton(
                onClick = onOpenTasks,
                contentPadding = PaddingValues(horizontal = 0.dp),
                modifier = Modifier.heightIn(min = 40.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = Mist, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(tr("Add task"), color = Mist, style = MaterialTheme.typography.labelMedium)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                activeDueHabits.forEachIndexed { idx, habit ->
                    if (idx > 0) SectionDivider()
                    val done = Metrics.completion(habit, logs, todayIso)
                    val type = habit.optString("type", "habit")
                    val current = logs.firstOrNull {
                        it.ownerId == habit.optString("id") && it.date == todayIso
                    }?.value ?: 0.0
                    val target = habit.optDouble("target", 1.0).coerceAtLeast(1.0)
                    val isCounter = type in listOf("counter", "duration", "target")
                    val progressText = if (isCounter) {
                        val unit = habit.optString("unit").trim()
                        val fmtVal = if (current % 1.0 == 0.0) current.toInt().toString() else "%.1f".format(current)
                        val fmtTgt = if (target % 1.0 == 0.0) target.toInt().toString() else "%.1f".format(target)
                        "$fmtVal/$fmtTgt${if (unit.isNotEmpty()) " $unit" else ""}"
                    } else ""

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(RadiusSm))
                            .clickable {
                                val handled = TrackActions.quickToggleOrStep(store, habit, todayIso, which = "plus")
                                if (!handled) onManageHabits()
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (done) Mint else GlassLight)
                                .border(1.dp, if (done) Mint else OutlineSubtle, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (done) {
                                Icon(Icons.Rounded.Check, contentDescription = tr("Done"), tint = Night, modifier = Modifier.size(15.dp))
                            } else if (isCounter) {
                                Icon(Icons.Rounded.Add, contentDescription = tr("Add"), tint = Ice, modifier = Modifier.size(14.dp))
                            }
                        }
                        Text(
                            tr(habit.optString("name")),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (done) Mist else MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (progressText.isNotEmpty()) {
                            Text(
                                progressText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (done) Mint else Mist
                            )
                        }
                    }
                }

                if (activeDueHabits.isNotEmpty() && actionTasks.isNotEmpty()) {
                    SectionDivider()
                }

                actionTasks.forEachIndexed { idx, task ->
                    if (idx > 0) SectionDivider()
                    val done = task.optBoolean("done")
                    val overdue = TaskHistory.isOverdue(task, todayIso)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(RadiusSm))
                            .clickable { TaskActions.toggleDone(store, task, !done, todayIso) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            if (done) Icons.Rounded.Check else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (done) tr("Completed") else tr("Mark done"),
                            tint = if (done) Mint else if (overdue) Warning else Mist,
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            task.optString("name"),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (overdue && !done) FontWeight.Medium else FontWeight.Normal,
                                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (done) Mist else MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (overdue && !done) {
                            Text(tr("OVERDUE"), style = MaterialTheme.typography.labelSmall, color = Warning)
                        }
                    }
                }
            }
        }
    }
}

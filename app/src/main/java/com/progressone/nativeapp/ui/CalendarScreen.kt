package com.progressone.nativeapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.progressone.nativeapp.data.CalendarProgressEngine
import com.progressone.nativeapp.data.CalendarProgressModel
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.ProgressBreakdown
import com.progressone.nativeapp.data.TaskHistory
import com.progressone.nativeapp.data.enabledModuleIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private fun calendarFullDateFormatter(): DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", AppLocalization.locale)

private fun calendarShortDateFormatter(): DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", AppLocalization.locale)
private val CalendarWeekdayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
private val CalendarModuleLabels = mapOf(
    "track" to "Tracker",
    "tasks" to "Tasks",
    "food" to "Food",
    "gym" to "Gym",
    "sleep" to "Sleep",
    "knowledge" to "Knowledge",
    "challenges" to "Challenges",
    "social" to "Social monitor",
    "school" to "School",
    "money" to "Money",
)

/**
 * A compact annual view of the user's local progress. Tapping a heatmap cell selects that day and
 * reports it through [onDateSelected]; the selected date is always shown in the details card below.
 */
@Composable
fun CalendarScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    onDateSelected: (LocalDate) -> Unit = {},
    sleepTargetHours: Double? = null,
) {
    val today = remember { LocalDate.now() }
    var displayedYear by rememberSaveable { mutableStateOf(today.year) }
    var selectedIso by rememberSaveable { mutableStateOf(today.toString()) }
    val selectedDate = remember(selectedIso) { parseCalendarDate(selectedIso) ?: today }

    // Preferences are read off the UI thread. An explicit target can be supplied by the owner;
    // otherwise Calendar reads the configured sleep_target_hours value itself.
    val configuredSleepTarget by produceState(
        initialValue = 8.0,
        store,
        store.revision,
        sleepTargetHours,
    ) {
        value = withContext(Dispatchers.IO) {
            val explicit = sleepTargetHours?.takeIf { it.isFinite() && it > 0.0 }
            (explicit ?: store.setting("sleep_target_hours", "8").toDoubleOrNull() ?: 8.0)
                .coerceIn(4.0, 12.0)
        }
    }
    val enabledIds by produceState<Set<String>>(emptySet(), store, store.revision) {
        value = withContext(Dispatchers.IO) { store.enabledModuleIds() }
    }

    // Annual history and streak are pure CPU work. Calculate the complete model away from the
    // Compose/UI thread and keep the screen responsive while a large year is processed.
    val progressModel by produceState<CalendarProgressModel?>(
        initialValue = null,
        snapshot,
        enabledIds,
        displayedYear,
        selectedDate,
        today,
        configuredSleepTarget,
    ) {
        if (enabledIds.isNotEmpty()) {
            value = withContext(Dispatchers.Default) {
                CalendarProgressEngine.calculate(
                    snapshot = snapshot,
                    enabledModules = enabledIds,
                    year = displayedYear,
                    selectedDate = selectedDate,
                    today = today,
                    sleepTargetHours = configuredSleepTarget,
                    lookbackDays = 730,
                )
            }
        }
    }
    val currentModel = progressModel?.takeIf {
        it.year == displayedYear &&
            it.selectedDate == selectedDate.toString() &&
            it.enabledModules == enabledIds &&
            it.sleepTargetHours == configuredSleepTarget
    }
    val yearHistory = currentModel?.history.orEmpty()
    val selectedProgress = currentModel?.selectedProgress ?: ProgressBreakdown()
    val currentStreak = currentModel?.currentStreak ?: 0
    val activeDays = currentModel?.activeDays ?: 0
    val activeMonths = currentModel?.activeMonths ?: 0
    val averageScore = currentModel?.averageScore ?: 0
    val selectedTaskStats = remember(snapshot.tasks, selectedDate) {
        calendarTaskStats(snapshot.tasks, selectedDate)
    }
    val commitments = remember(snapshot.tasks, today) {
        calendarCommitments(snapshot.tasks, today)
    }
    val overdueTint = MaterialTheme.colorScheme.error
    val dueTodayTint = Ice
    val upcomingTint = Mint
    val unscheduledTint = Lavender

    fun moveToYear(year: Int) {
        val safeYear = year.coerceIn(1, 9999)
        val nextDate = runCatching {
            LocalDate.of(safeYear, selectedDate.monthValue, selectedDate.dayOfMonth)
        }.getOrElse {
            LocalDate.of(safeYear, selectedDate.monthValue, 1)
        }
        displayedYear = safeYear
        selectedIso = nextDate.toString()
        onDateSelected(nextDate)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            PageHeading(
                "HISTORY",
                "Calendar",
                "",
            )
        }

        item {
            CalendarYearNavigator(
                year = displayedYear,
                currentYear = today.year,
                onPrevious = { moveToYear(displayedYear - 1) },
                onNext = { moveToYear(displayedYear + 1) },
                onToday = {
                    displayedYear = today.year
                    selectedIso = today.toString()
                    onDateSelected(today)
                },
            )
        }

        item {
            CalendarMomentumCard(
                streak = currentStreak,
                activeDays = activeDays,
                activeMonths = activeMonths,
                averageScore = averageScore,
                hasActiveDays = activeDays > 0,
            )
        }

        item {
            CalendarHeatmapCard(
                year = displayedYear,
                history = yearHistory,
                selectedDate = selectedDate,
                today = today,
                onDateSelected = { date ->
                    selectedIso = date.toString()
                    onDateSelected(date)
                },
            )
        }

        item {
            CalendarSelectedDayCard(
                date = selectedDate,
                today = today,
                progress = selectedProgress,
                taskStats = selectedTaskStats,
            )
        }

        item {
            SectionHeading("Commitments", "")
        }

        val overdue = commitments.filter { it.status(today) == CalendarCommitmentStatus.OVERDUE }
        val dueToday = commitments.filter { it.status(today) == CalendarCommitmentStatus.DUE_TODAY }
        val upcoming = commitments.filter { it.status(today) == CalendarCommitmentStatus.UPCOMING }
        val unscheduled = commitments.filter { it.status(today) == CalendarCommitmentStatus.UNSCHEDULED }

        if (commitments.isEmpty()) {
            item {
                FrostCard(Modifier.fillMaxWidth()) {
                    Text(tr("No open commitments"), color = MaterialTheme.colorScheme.onBackground)
                    Text(tr("Tasks with a due date will appear here."), color = Mist)
                }
            }
        } else {
            CalendarCommitmentGroup(
                label = "Overdue",
                commitments = overdue,
                today = today,
                selectedDate = selectedDate,
                tint = overdueTint,
            )
            CalendarCommitmentGroup(
                label = "Due today",
                commitments = dueToday,
                today = today,
                selectedDate = selectedDate,
                tint = dueTodayTint,
            )
            CalendarCommitmentGroup(
                label = "Upcoming",
                commitments = upcoming,
                today = today,
                selectedDate = selectedDate,
                tint = upcomingTint,
            )
            CalendarCommitmentGroup(
                label = "No due date",
                commitments = unscheduled,
                today = today,
                selectedDate = selectedDate,
                tint = unscheduledTint,
            )
        }
    }
}

@Composable
private fun CalendarYearNavigator(
    year: Int,
    currentYear: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
) {
    FrostCard(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onPrevious, enabled = year > 1) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = tr("Previous year"))
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    year.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                )
                Text(tr("Annual overview"), style = MaterialTheme.typography.labelSmall, color = Mist)
            }
            IconButton(onClick = onNext, enabled = year < currentYear) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = tr("Next year"))
            }
            TextButton(onClick = onToday) {
                Text(tr("Today"))
            }
        }
    }
}

@Composable
private fun CalendarMomentumCard(
    streak: Int,
    activeDays: Int,
    activeMonths: Int,
    averageScore: Int,
    hasActiveDays: Boolean,
) {
    FrostCard(Modifier.fillMaxWidth(), highlighted = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Mint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Mint)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Eyebrow("CURRENT STREAK", Mint)
                Text(
                    "$streak ${tr(if (streak == 1) "day" else "days")}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Ice,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    when {
                        streak == 0 -> tr("Record an activity to begin a new streak.")
                        streak == 1 -> tr("One active day so far. Keep the rhythm going.")
                        else -> trf("%d consecutive days with recorded activity.", streak)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SmallStat("ACTIVE DAYS", activeDays.toString(), Modifier.weight(1f), Ice)
            SmallStat("ACTIVE MONTHS", activeMonths.toString(), Modifier.weight(1f), Mint)
            SmallStat(
                label = "AVG SCORE",
                value = if (hasActiveDays) "$averageScore%" else "—",
                modifier = Modifier.weight(1f),
                tint = Lavender,
            )
        }
    }
}

@Composable
private fun CalendarHeatmapCard(
    year: Int,
    history: Map<String, ProgressBreakdown>,
    selectedDate: LocalDate,
    today: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
) {
    FrostCard(Modifier.fillMaxWidth()) {
        SectionHeading("Activity", "")
        CalendarHeatmap(
            year = year,
            history = history,
            selectedDate = selectedDate,
            today = today,
            onDateSelected = onDateSelected,
        )
        HorizontalDivider(color = GlassLight)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Less"), style = MaterialTheme.typography.labelSmall, color = Mist)
            Spacer(Modifier.width(6.dp))
            listOf(0.28f, 0.52f, 0.76f, 1f).forEach { alpha ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .size(11.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Mint.copy(alpha = alpha)),
                )
            }
            Spacer(Modifier.width(4.dp))
            Text(tr("More"), style = MaterialTheme.typography.labelSmall, color = Mist)
        }
    }
}

@Composable
private fun CalendarHeatmap(
    year: Int,
    history: Map<String, ProgressBreakdown>,
    selectedDate: LocalDate,
    today: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
) {
    val language = AppLocalization.currentLanguage
    val weeks = remember(year, language) { calendarHeatmapWeeks(year, AppLocalization.locale) }
    val horizontalScroll = rememberScrollState()
    val cellSize = 13.dp
    val cellGap = 2.dp
    val weekWidth = 15.dp
    val monthHeaderHeight = 20.dp
    val density = androidx.compose.ui.platform.LocalDensity.current
    androidx.compose.runtime.LaunchedEffect(year, today) {
        if (year == today.year) {
            val idx = weeks.indexOfFirst { today in it.dates }
            if (idx > 6) {
                val px = with(density) { (weekWidth * (idx - 6)).roundToPx() }
                horizontalScroll.scrollTo(px)
            }
        } else {
            horizontalScroll.scrollTo(0)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Column(Modifier.width(34.dp)) {
            Spacer(Modifier.height(monthHeaderHeight))
            CalendarWeekdayLabels.forEachIndexed { index, label ->
                Box(
                    modifier = Modifier.height(if (index == CalendarWeekdayLabels.lastIndex) cellSize else weekWidth),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        tr(label),
                        fontSize = 9.sp,
                        lineHeight = 10.sp,
                        color = Mist,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(horizontalScroll),
        ) {
            Row(Modifier.height(monthHeaderHeight)) {
                weeks.forEach { week ->
                    Box(
                        modifier = Modifier.width(weekWidth),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (week.monthLabel != null) {
                            Text(
                                week.monthLabel,
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                color = Mist,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Visible
                            )
                        }
                    }
                }
            }
            Row {
                weeks.forEach { week ->
                    Column(verticalArrangement = Arrangement.spacedBy(cellGap)) {
                        week.dates.forEach { date ->
                            val inYear = date.year == year
                            val progress = history[date.toString()]
                            CalendarHeatmapCell(
                                date = date,
                                progress = progress,
                                inYear = inYear,
                                selected = inYear && date == selectedDate,
                                isToday = inYear && date == today,
                                currentDate = today,
                                size = cellSize,
                                onClick = { if (inYear) onDateSelected(date) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarHeatmapCell(
    date: LocalDate,
    progress: ProgressBreakdown?,
    inYear: Boolean,
    selected: Boolean,
    isToday: Boolean,
    currentDate: LocalDate,
    size: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(2.dp)
    val cellColor = when {
        !inYear -> Color.Transparent
        date.isAfter(currentDate) -> GlassLight.copy(alpha = 0.42f)
        progress == null || progress.completedActions <= 0 -> GlassLight
        else -> Mint.copy(
            alpha = when {
                progress.score >= 80 -> 1f
                progress.score >= 55 -> 0.76f
                progress.score >= 30 -> 0.52f
                else -> 0.28f
            },
        )
    }
    val borderColor = when {
        selected -> Ice
        isToday -> Lavender
        else -> Color.Transparent
    }
    val borderWidth = when {
        selected -> 1.5.dp
        isToday -> 1.dp
        else -> 0.dp
    }
    val actionCount = progress?.completedActions ?: 0
    val description = if (inYear) {
        "$date, ${if (actionCount == 1) "1 activity" else "$actionCount activities"}, score ${progress?.score ?: 0}"
    } else {
        ""
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(cellColor)
            .border(borderWidth, borderColor, shape)
            .then(if (inYear) Modifier.clickable(onClick = onClick) else Modifier)
            .semantics { contentDescription = description },
    )
}

@Composable
private fun CalendarSelectedDayCard(
    date: LocalDate,
    today: LocalDate,
    progress: ProgressBreakdown,
    taskStats: CalendarTaskDayStats,
) {
    FrostCard(Modifier.fillMaxWidth(), highlighted = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Eyebrow(if (date == today) "TODAY · SELECTED" else "SELECTED DAY", if (date == today) Mint else Ice)
                Text(
                    date.format(calendarFullDateFormatter()),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    when {
                        date.isAfter(today) -> tr("No activity yet")
                        progress.completedActions == 0 -> tr("No activity recorded")
                        progress.completedActions == 1 -> tr("1 activity recorded")
                        else -> trf("%d activities recorded", progress.completedActions)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist,
                )
            }
            ProgressRing(
                progress = progress.score / 100f,
                modifier = Modifier.size(76.dp),
                caption = "score",
                sizeDp = 76.dp,
            )
        }

        HorizontalDivider(color = GlassLight)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "${progress.score} / 100",
                    style = MaterialTheme.typography.titleLarge,
                    color = Ice,
                    fontWeight = FontWeight.Bold,
                )
                Text(tr("Daily score"), style = MaterialTheme.typography.labelSmall, color = Mist)
            }
            Column(Modifier.weight(1f)) {
                Text(
                    when {
                        taskStats.due == 0 && taskStats.completed == 0 -> tr("No commitments")
                        taskStats.due == 0 -> trf("%d completed", taskStats.completed)
                        taskStats.completed == 0 -> trf("%d due", taskStats.due)
                        else -> trf("%d done · %d due", taskStats.completed, taskStats.due)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(tr("Task activity"), style = MaterialTheme.typography.labelSmall, color = Mist)
            }
        }

        if (progress.moduleScores.isNotEmpty()) {
            Text(tr("Daily breakdown"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            progress.moduleScores.forEach { (moduleId, score) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        tr(CalendarModuleLabels[moduleId] ?: moduleId.replaceFirstChar { it.uppercase() }),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = Mist,
                    )
                    Text(
                        "$score%",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (score >= 70) Mint else Ice,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                LinearProgressIndicator(
                    progress = { score / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp),
                    color = if (score >= 70) Mint else Ice,
                    trackColor = GlassLight,
                )
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.CalendarCommitmentGroup(
    label: String,
    commitments: List<CalendarCommitment>,
    today: LocalDate,
    selectedDate: LocalDate,
    tint: Color,
) {
    if (commitments.isEmpty()) return
    item {
        Eyebrow("$label · ${commitments.size}", tint)
    }
    items(
        items = commitments,
        key = { it.key },
    ) { commitment ->
        CalendarCommitmentCard(commitment, today, selectedDate)
    }
}

@Composable
private fun CalendarCommitmentCard(
    commitment: CalendarCommitment,
    today: LocalDate,
    selectedDate: LocalDate,
) {
    val status = commitment.status(today)
    val tint = when (status) {
        CalendarCommitmentStatus.OVERDUE -> MaterialTheme.colorScheme.error
        CalendarCommitmentStatus.DUE_TODAY -> Ice
        CalendarCommitmentStatus.UPCOMING -> Mint
        CalendarCommitmentStatus.UNSCHEDULED -> Lavender
    }
    val dueText = when (status) {
        CalendarCommitmentStatus.OVERDUE -> "${tr("Overdue")} · ${commitment.dueDate?.format(calendarShortDateFormatter())}"
        CalendarCommitmentStatus.DUE_TODAY -> tr("Due today")
        CalendarCommitmentStatus.UPCOMING -> "${tr("Due")} ${commitment.dueDate?.format(calendarShortDateFormatter())}"
        CalendarCommitmentStatus.UNSCHEDULED -> tr("No due date")
    }

    FrostCard(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(tint),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp),
            ) {
                Text(
                    commitment.task.optString("name").ifBlank { tr("Untitled commitment") },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    dueText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (status == CalendarCommitmentStatus.OVERDUE) tint else Mist,
                )
            }
            if (commitment.dueDate == selectedDate) {
                Text(tr("SELECTED"), style = MaterialTheme.typography.labelSmall, color = Ice)
            }
        }
    }
}

private data class CalendarHeatmapWeek(
    val dates: List<LocalDate>,
    val monthLabel: String?,
)

private data class CalendarTaskDayStats(
    val due: Int,
    val completed: Int,
)

private enum class CalendarCommitmentStatus {
    OVERDUE,
    DUE_TODAY,
    UPCOMING,
    UNSCHEDULED,
}

private data class CalendarCommitment(
    val task: JSONObject,
    val dueDate: LocalDate?,
    val originalIndex: Int,
) {
    val key: String = "calendar_commitment_${originalIndex}_${task.optString("id")}"

    fun status(today: LocalDate): CalendarCommitmentStatus = when {
        dueDate == null -> CalendarCommitmentStatus.UNSCHEDULED
        dueDate.isBefore(today) -> CalendarCommitmentStatus.OVERDUE
        dueDate == today -> CalendarCommitmentStatus.DUE_TODAY
        else -> CalendarCommitmentStatus.UPCOMING
    }
}

private fun calendarHeatmapWeeks(year: Int, locale: Locale): List<CalendarHeatmapWeek> {
    val firstDay = LocalDate.of(year, 1, 1)
    val lastDay = LocalDate.of(year, 12, 31)
    val gridStart = firstDay.minusDays((firstDay.dayOfWeek.value - 1).toLong())
    val gridEnd = lastDay.plusDays((7 - lastDay.dayOfWeek.value).toLong())
    val weekCount = ((gridEnd.toEpochDay() - gridStart.toEpochDay()) / 7 + 1).toInt()

    return List(weekCount) { weekIndex ->
        val dates = List(7) { weekdayIndex ->
            gridStart.plusDays((weekIndex * 7 + weekdayIndex).toLong())
        }
        val firstInMonth = dates.firstOrNull { it.year == year && it.dayOfMonth == 1 }
        val monthLabel = firstInMonth?.month?.getDisplayName(TextStyle.SHORT, locale)
        CalendarHeatmapWeek(dates, monthLabel)
    }
}

private fun calendarTaskStats(tasks: List<JSONObject>, date: LocalDate): CalendarTaskDayStats {
    val due = tasks.count { calendarTaskDueDate(it) == date }
    val completed = tasks.count { task ->
        date.toString() in TaskHistory.completedDates(task)
    }
    return CalendarTaskDayStats(due, completed)
}

private fun calendarCommitments(tasks: List<JSONObject>, today: LocalDate): List<CalendarCommitment> {
    return tasks.mapIndexedNotNull { index, task ->
        if (task.optBoolean("done")) {
            null
        } else {
            CalendarCommitment(task, calendarTaskDueDate(task), index)
        }
    }.sortedWith(
        compareBy<CalendarCommitment> { commitment ->
            when (commitment.status(today)) {
                CalendarCommitmentStatus.OVERDUE -> 0
                CalendarCommitmentStatus.DUE_TODAY -> 1
                CalendarCommitmentStatus.UPCOMING -> 2
                CalendarCommitmentStatus.UNSCHEDULED -> 3
            }
        }.thenBy { it.dueDate?.toString() ?: "" }
            .thenBy { it.originalIndex },
    )
}

private fun calendarTaskDueDate(task: JSONObject): LocalDate? =
    parseCalendarDate(task.optString("due"))

private fun parseCalendarDate(value: String): LocalDate? {
    val iso = value.trim().take(10)
    if (iso.length < 10) return null
    return runCatching { LocalDate.parse(iso) }.getOrNull()
}

package com.progressone.nativeapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.ai.AiClient
import com.progressone.nativeapp.ai.AiContextBuilder
import com.progressone.nativeapp.ai.AiSettings
import com.progressone.nativeapp.culture.CultureTtsService
import com.progressone.nativeapp.data.*
import com.progressone.nativeapp.ui.today.*
import com.progressone.nativeapp.weather.WeatherService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

private data class GlanceChip(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val routeKey: String
)

/**
 * Unified Daily Cockpit (v3.0):
 * 1. Signature 1% Hero Band (270° split-arc, streak pill, synthesis, expandable weights)
 * 2. Interactive Daily Rhythm Card (live 1-tap habits & tasks + Day-1 starter chips)
 * 3. Unified Body Pulse Strip (Nutrition · Training · Recovery)
 * 4. Sophia Daily Knowledge + Quote + active PDF resume pill
 * 5. Compact Coach + Urgent-only alerts (0–2) + quiet glance chips for remaining optional modules
 */
@Composable
fun TodayScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    isEnabled: (String) -> Boolean,
    onOpen: (String) -> Unit
) {
    val today = LocalDate.now()
    val todayIso = today.toString()
    val currentHour = LocalTime.now().hour
    val context = LocalContext.current
    val activeGoals = snapshot.trackers.filterNot { it.optBoolean("archived") }
    val reduceMotion = remember(store.revision) { store.setting("reduce_motion", "false") == "true" }
    val enabledIds by produceState<Set<String>>(emptySet(), store.revision) {
        value = withContext(Dispatchers.IO) { store.enabledModuleIds() }
    }
    val (goalsTodayDone, goalsTodayTotal) = Metrics.daySummary(activeGoals, snapshot.logs, todayIso)
    val todayTasksLeft = snapshot.tasks.count {
        !it.optBoolean("done") && (TaskHistory.dueDate(it)?.toString() == todayIso || TaskHistory.isOverdue(it, todayIso))
    }

    val sleepTarget by produceState(8.0, store.revision, enabledIds) {
        value = withContext(Dispatchers.IO) {
            if ("sleep" in enabledIds) {
                (store.setting("sleep_target_hours", "8").toDoubleOrNull() ?: 8.0).coerceIn(4.0, 12.0)
            } else 8.0
        }
    }
    val foodTargetKcal = remember(store.revision) {
        store.setting("food_target_kcal", "2200").toDoubleOrNull() ?: 2200.0
    }
    val socialHasPermission by produceState(false, store.revision, isEnabled("social")) {
        value = if (isEnabled("social")) {
            withContext(Dispatchers.IO) { runCatching { SocialUtils.hasUsagePermission(context) }.getOrDefault(false) }
        } else false
    }
    val socialScore by produceState<Int?>(initialValue = null, store.revision, isEnabled("social"), socialHasPermission) {
        value = if (isEnabled("social") && socialHasPermission) {
            withContext(Dispatchers.IO) { runCatching { SocialUtils.score(context, store) }.getOrNull() }
        } else null
    }
    val cachedTempC = remember(store.revision) {
        WeatherService.saved(store)?.temp
    }

    val culturePlayback by CultureTtsService.state.collectAsState()
    val cultureResume = remember(culturePlayback, isEnabled("culture")) {
        if (isEnabled("culture") && culturePlayback.title.isNotBlank()) {
            CultureResumeState(
                title = culturePlayback.title,
                pageIndex = culturePlayback.pageIndex,
                totalPages = culturePlayback.totalPages,
                isPlaying = culturePlayback.isPlaying
            )
        } else null
    }

    val knowledgeSummary = remember(snapshot.knowledgeProgress, todayIso) {
        KnowledgeEngine.summary(snapshot, todayIso)
    }
    val knowledgeMap = remember(snapshot.knowledgeProgress) {
        KnowledgeEngine.progressByLessonId(snapshot.knowledgeProgress)
    }
    val todayLesson = remember(today) { KnowledgeEngine.todayLesson(today) }

    val homeProgress by produceState<HomeProgressModel?>(
        initialValue = null,
        snapshot, enabledIds, socialScore, sleepTarget, todayIso
    ) {
        if (enabledIds.isNotEmpty()) {
            value = withContext(Dispatchers.Default) {
                HomeProgressEngine.calculate(
                    snapshot = snapshot,
                    enabledModules = enabledIds,
                    socialScore = socialScore,
                    date = todayIso,
                    today = today,
                    sleepTargetHours = sleepTarget,
                    lookbackDays = 365
                )
            }
        }
    }
    val currentHomeProgress = homeProgress?.takeIf {
        it.enabledModules == enabledIds &&
            it.socialScore == socialScore &&
            it.sleepTargetHours == sleepTarget
    }
    val dailyBreakdown = currentHomeProgress?.dailyBreakdown ?: ProgressBreakdown()
    val dailyStreak = currentHomeProgress?.streak ?: 0
    val bodyPulse = remember(snapshot, enabledIds, todayIso, foodTargetKcal, sleepTarget) {
        buildBodyPulseModel(snapshot, enabledIds, todayIso, foodTargetKcal, sleepTarget)
    }
    val synthesisLine = remember(goalsTodayDone, goalsTodayTotal, bodyPulse, knowledgeSummary.todayCompletedCount, AppLocalization.currentLanguage) {
        buildList {
            if (goalsTodayTotal > 0) add("$goalsTodayDone/$goalsTodayTotal ${tr("habits")}")
            if (bodyPulse.showNutrition && bodyPulse.todayKcal > 0) add("${bodyPulse.todayKcal} kcal")
            if (bodyPulse.showRecovery && bodyPulse.sleepMinutes != null) {
                add("${bodyPulse.sleepMinutes / 60}h ${bodyPulse.sleepMinutes % 60}m")
            }
            if (bodyPulse.showTraining && bodyPulse.trainedToday) add("${bodyPulse.workoutMinutes}m")
            if (knowledgeSummary.todayCompletedCount > 0) add(tr("Lesson ✓"))
        }.joinToString(" · ")
    }

    val coachInsight = remember(snapshot, enabledIds, dailyBreakdown.score, sleepTarget, todayIso) {
        LocalCoachEngine.home(
            snapshot = snapshot,
            enabledModules = enabledIds,
            totalScore = dailyBreakdown.score,
            sleepTargetHours = sleepTarget,
            date = todayIso
        )
    }
    val urgentActions = remember(snapshot, enabledIds, todayIso, sleepTarget, currentHour) {
        buildNextActions(
            snapshot = snapshot,
            enabledModules = enabledIds,
            date = todayIso,
            maxItems = 2,
            urgentOnly = true,
            sleepTargetHours = sleepTarget,
            hourOfDay = currentHour
        )
    }
    val glanceChips = remember(snapshot, enabledIds, todayIso, socialScore, cachedTempC, AppLocalization.currentLanguage) {
        buildList {
            if ("money" in enabledIds) {
                val month = todayIso.take(7)
                val spent = snapshot.transactions
                    .filter { it.optString("type") != "income" && it.optString("date").startsWith(month) }
                    .sumOf { it.optDouble("amount", 0.0) }
                val budget = snapshot.budgetsByMonth[month] ?: snapshot.monthBudget
                val text = if (budget > 0.0) "${tr("Money")} €${spent.roundToInt()}/€${budget.roundToInt()}"
                else "${tr("Money")} €${spent.roundToInt()}"
                add(GlanceChip("money", text, Icons.Rounded.AccountBalanceWallet, "money"))
            }
            if ("school" in enabledIds) {
                val nextExamDays = snapshot.exams.mapNotNull { exam ->
                    val d = runCatching { LocalDate.parse(exam.optString("date")) }.getOrNull() ?: return@mapNotNull null
                    val diff = ChronoUnit.DAYS.between(today, d).toInt()
                    if (diff >= 0) diff else null
                }.minOrNull()
                val text = if (nextExamDays != null) trf("Exam %dd", nextExamDays) else tr("School")
                add(GlanceChip("school", text, Icons.Rounded.School, "school"))
            }
            if ("social" in enabledIds) {
                val text = socialScore?.let { "${tr("Focus")} $it%" } ?: tr("Focus")
                add(GlanceChip("social", text, Icons.Rounded.PhonelinkLock, "social"))
            }
            if ("wardrobe" in enabledIds) {
                val temp = cachedTempC?.takeIf { it.isFinite() }?.let { " · ${it.roundToInt()}°" }.orEmpty()
                val text = if (snapshot.garments.isNotEmpty()) "${tr("Wardrobe")} ${snapshot.garments.size}$temp" else tr("Wardrobe")
                add(GlanceChip("wardrobe", text, Icons.Rounded.Checkroom, "wardrobe"))
            }
            if ("challenges" in enabledIds) {
                val active = snapshot.challenges.count { !it.optBoolean("finished") }
                val text = if (active > 0) "$active ${tr("Challenges")}" else tr("Challenges")
                add(GlanceChip("challenges", text, Icons.Rounded.Flag, "challenges"))
            }
        }
    }

    val scope = rememberCoroutineScope()
    val aiSettings = remember(store.revision) { AiSettings.load(store) }
    var aiBusy by remember { mutableStateOf(false) }
    var aiReplyText by remember(todayIso) { mutableStateOf<String?>(null) }
    var aiReplyTimestamp by remember(todayIso) { mutableStateOf<String?>(null) }
    val aiHost = remember(aiSettings.endpoint) {
        AiClient.validateEndpoint(aiSettings.endpoint).getOrNull()?.host.orEmpty()
    }
    val dateLabel = remember(todayIso, AppLocalization.currentLanguage) {
        today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", AppLocalization.locale))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = SpaceSm),
        verticalArrangement = Arrangement.spacedBy(SpaceMd)
    ) {
        // 1. Signature 1% Hero Band
        item {
            TodayHeroCard(
                dateLabel = dateLabel,
                dailyBreakdown = dailyBreakdown,
                dailyStreak = dailyStreak,
                goalsTodayDone = goalsTodayDone,
                goalsTodayTotal = goalsTodayTotal,
                todayTasksLeft = todayTasksLeft,
                knowledgeDoneToday = knowledgeSummary.todayCompletedCount,
                synthesisLine = synthesisLine,
                reduceMotion = reduceMotion,
                onOpenCalendar = { onOpen(AppRoute.Life(LifeTab.CALENDAR).key) }
            )
        }

        // 2. Interactive Daily Rhythm (1-tap habits & tasks + Day-1 starter chips)
        item {
            TodayRhythmCard(
                store = store,
                habits = snapshot.trackers,
                logs = snapshot.logs,
                tasks = snapshot.tasks,
                todayIso = todayIso,
                onManageHabits = { onOpen(AppRoute.Life(LifeTab.HABITS).key) },
                onOpenTasks = { onOpen(AppRoute.Life(LifeTab.TASKS).key) }
            )
        }

        // 3. Unified Body Pulse Strip
        if (bodyPulse.isVisible) {
            item {
                TodayBodyStrip(
                    model = bodyPulse,
                    onOpenTab = { tab -> onOpen(AppRoute.Body(tab).key) }
                )
            }
        }

        // 4. Sophia Daily Knowledge + Quote + PDF Resume Pill
        if (isEnabled("knowledge") || isEnabled("quotes") || cultureResume != null) {
            item {
                TodayKnowledgeCard(
                    showKnowledge = isEnabled("knowledge"),
                    showQuote = isEnabled("quotes"),
                    lesson = todayLesson,
                    lessonProgress = knowledgeMap[todayLesson.id],
                    knowledgeStreak = knowledgeSummary.streakDays,
                    dailyScore = dailyBreakdown.score,
                    store = store,
                    cultureResume = cultureResume,
                    onReadLesson = { id -> onOpen(AppRoute.KnowledgeReader(id).key) },
                    onOpenMind = { onOpen(AppRoute.Mind(MindTab.KNOWLEDGE).key) },
                    onOpenLibrary = { onOpen(AppRoute.Mind(MindTab.LIBRARY).key) }
                )
            }
        }

        // 5a. Compact Coach Card
        item {
            TodayCoachSection(
                insight = coachInsight,
                onAction = onOpen,
                aiAvailable = aiSettings.isConfigured,
                aiBusy = aiBusy,
                aiSendingLabel = if (aiHost.isNotBlank()) trf("Sending summary to %s…", aiHost) else tr("Sending summary…"),
                aiReplyText = aiReplyText,
                aiReplyTimestamp = aiReplyTimestamp,
                onAskAi = {
                    if (!aiBusy && aiSettings.isConfigured) {
                        scope.launch {
                            aiBusy = true
                            val ctxJson = AiContextBuilder.buildCoachContext(
                                snapshot = snapshot,
                                enabledModules = enabledIds,
                                breakdown = dailyBreakdown,
                                streak = dailyStreak,
                                date = todayIso,
                                language = AppLocalization.currentLanguage
                            )
                            val reply = AiClient.askCoach(
                                settings = aiSettings,
                                contextJson = ctxJson,
                                fallback = coachInsight,
                                language = AppLocalization.currentLanguage
                            )
                            aiBusy = false
                            if (reply.isAi) {
                                aiReplyText = reply.text
                                aiReplyTimestamp = reply.timestampHHmm
                            } else {
                                aiReplyText = null
                                aiReplyTimestamp = null
                            }
                        }
                    }
                }
            )
        }

        // 5b. Urgent-only Alerts (0–2, completely hidden when calm)
        if (urgentActions.isNotEmpty()) {
            item {
                Eyebrow("URGENT PRIORITIES", Warning)
            }
            items(urgentActions, key = { it.id }) { action ->
                FrostCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpen(action.route.key) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(tr(action.title), style = MaterialTheme.typography.titleSmall)
                            Text(tr(action.subtitle), style = MaterialTheme.typography.bodySmall, color = Mist)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Mist)
                    }
                }
            }
        }

        // 5c. Quiet Glance Chips for remaining optional modules
        if (glanceChips.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(SpaceSm)) {
                    items(glanceChips, key = { it.id }) { chip ->
                        val shape = RoundedCornerShape(RadiusLg)
                        Row(
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .clip(shape)
                                .background(Glass)
                                .border(1.dp, OutlineSubtle, shape)
                                .clickable { onOpen(chip.routeKey) }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(chip.icon, contentDescription = null, tint = Mist, modifier = Modifier.size(15.dp))
                            Text(
                                chip.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

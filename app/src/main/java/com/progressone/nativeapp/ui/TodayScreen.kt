package com.progressone.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.ai.AiClient
import com.progressone.nativeapp.ai.AiContextBuilder
import com.progressone.nativeapp.ai.AiSettings
import com.progressone.nativeapp.data.HomeProgressEngine
import com.progressone.nativeapp.data.HomeProgressModel
import com.progressone.nativeapp.data.LocalCoachEngine
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.Metrics
import com.progressone.nativeapp.data.ProgressBreakdown
import com.progressone.nativeapp.data.SocialUtils
import com.progressone.nativeapp.data.TaskHistory
import com.progressone.nativeapp.data.enabledModuleIds
import com.progressone.nativeapp.ui.today.TodayCoachSection
import com.progressone.nativeapp.ui.today.TodayHeroCard
import com.progressone.nativeapp.ui.today.TodayQuoteSlot
import com.progressone.nativeapp.ui.today.buildNextActions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Minimal 4-block Home screen:
 * 1. Hero score + streak
 * 2. Discreet daily quote (Task E)
 * 3. Coach card (with optional external AI in Task A)
 * 4. Next actions (max 3, contextual)
 */
@Composable
fun TodayScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    isEnabled: (String) -> Boolean,
    onOpen: (String) -> Unit
) {
    val todayIso = LocalDate.now().toString()
    val context = LocalContext.current
    val activeGoals = snapshot.trackers.filterNot { it.optBoolean("archived") }
    val reduceMotion = remember(store.revision) { store.setting("reduce_motion", "false") == "true" }
    val enabledIds by produceState<Set<String>>(emptySet(), store.revision) {
        value = withContext(Dispatchers.IO) { store.enabledModuleIds() }
    }
    val (goalsTodayDone, goalsTodayTotal) = Metrics.daySummary(activeGoals, snapshot.logs, todayIso)
    val todayTasksLeft = snapshot.tasks.count {
        !it.optBoolean("done") && TaskHistory.dueDate(it)?.toString() == todayIso
    }

    val sleepTarget by produceState(8.0, store.revision, enabledIds) {
        value = withContext(Dispatchers.IO) {
            if ("sleep" in enabledIds) {
                (store.setting("sleep_target_hours", "8").toDoubleOrNull() ?: 8.0).coerceIn(4.0, 12.0)
            } else 8.0
        }
    }
    val socialScore by produceState<Int?>(initialValue = null, store.revision, isEnabled("social")) {
        value = if (isEnabled("social")) {
            withContext(Dispatchers.IO) { runCatching { SocialUtils.score(context, store) }.getOrNull() }
        } else null
    }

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
                    today = LocalDate.parse(todayIso),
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
    val coachInsight = remember(snapshot, enabledIds, dailyBreakdown.score, sleepTarget, todayIso) {
        LocalCoachEngine.home(
            snapshot = snapshot,
            enabledModules = enabledIds,
            totalScore = dailyBreakdown.score,
            sleepTargetHours = sleepTarget,
            date = todayIso
        )
    }
    val nextActions = remember(snapshot, enabledIds, todayIso) {
        buildNextActions(snapshot, enabledIds, todayIso, maxItems = 3)
    }
    val scope = rememberCoroutineScope()
    val aiSettings = remember(store.revision) { AiSettings.load(store) }
    var aiBusy by remember { mutableStateOf(false) }
    var aiReplyText by remember(todayIso) { mutableStateOf<String?>(null) }
    var aiReplyTimestamp by remember(todayIso) { mutableStateOf<String?>(null) }
    val aiHost = remember(aiSettings.endpoint) {
        AiClient.validateEndpoint(aiSettings.endpoint).getOrNull()?.host.orEmpty()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = SpaceMd),
        verticalArrangement = Arrangement.spacedBy(SpaceMd)
    ) {
        item {
            Text(
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", AppLocalization.locale)),
                color = Mist,
                style = MaterialTheme.typography.bodySmall
            )
        }

        // 1. Hero score + streak
        item {
            TodayHeroCard(
                dailyBreakdown = dailyBreakdown,
                dailyStreak = dailyStreak,
                goalsTodayDone = goalsTodayDone,
                goalsTodayTotal = goalsTodayTotal,
                todayTasksLeft = todayTasksLeft,
                reduceMotion = reduceMotion
            )
        }

        // 2. Discreet motivational quote (Task E)
        item {
            TodayQuoteSlot(
                visible = isEnabled("quotes"),
                streak = dailyStreak,
                dailyScore = dailyBreakdown.score,
                store = store
            )
        }

        // 3. Coach card (explicit opt-in external AI request only)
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

        // 4. Next actions (max 3 contextual)
        if (nextActions.isNotEmpty()) {
            item {
                SectionHeading("Next actions", "Contextual priorities for today")
            }
            items(nextActions, key = { it.id }) { action ->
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

        item { Spacer(Modifier.height(80.dp)) }
    }
}

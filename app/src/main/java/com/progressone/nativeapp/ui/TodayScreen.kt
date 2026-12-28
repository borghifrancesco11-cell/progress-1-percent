package com.progressone.nativeapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.ai.AiClient
import com.progressone.nativeapp.ai.AiContextBuilder
import com.progressone.nativeapp.ai.AiSettings
import com.progressone.nativeapp.culture.CultureTtsService
import com.progressone.nativeapp.data.HomeProgressEngine
import com.progressone.nativeapp.data.HomeProgressModel
import com.progressone.nativeapp.data.LocalCoachEngine
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.Metrics
import com.progressone.nativeapp.data.ProgressBreakdown
import com.progressone.nativeapp.data.SocialUtils
import com.progressone.nativeapp.data.TaskHistory
import com.progressone.nativeapp.data.enabledModuleIds
import com.progressone.nativeapp.ui.today.CultureTileState
import com.progressone.nativeapp.ui.today.TodayCoachSection
import com.progressone.nativeapp.ui.today.TodayHeroCard
import com.progressone.nativeapp.ui.today.TodayModuleSection
import com.progressone.nativeapp.ui.today.TodayQuoteSlot
import com.progressone.nativeapp.ui.today.buildHomeModuleTiles
import com.progressone.nativeapp.ui.today.buildNextActions
import com.progressone.nativeapp.ui.today.groupHomeModuleTiles
import com.progressone.nativeapp.weather.WeatherService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Unified Home Hub:
 * 0. Date line
 * 1. Slim Hero score + streak ring (single numeral, tap to expand weights)
 * 2. Live Enabled Module Grid (1-tap access to every active module above the fold)
 * 3. Compact Coach card (deterministic local + optional explicit AI request)
 * 4. Urgent-only priorities (0–2 items, hidden when calm)
 * 5. Editorial daily quote colophon + Customize modules link
 */
@Composable
fun TodayScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    isEnabled: (String) -> Boolean,
    onOpen: (String) -> Unit
) {
    val todayIso = LocalDate.now().toString()
    val currentHour = LocalTime.now().hour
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
    val foodTargetKcal = remember(store.revision) {
        store.setting("food_target_kcal", "2200").toDoubleOrNull() ?: 2200.0
    }
    val socialMasterOn = remember(store.revision) {
        store.setting("social_monitor_enabled", "true") == "true"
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
    val cultureTileState = remember(culturePlayback) {
        CultureTileState(
            title = culturePlayback.title,
            pageIndex = culturePlayback.pageIndex,
            totalPages = culturePlayback.totalPages,
            isPlaying = culturePlayback.isPlaying,
        )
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
    val moduleGroups = remember(
        snapshot, enabledIds, todayIso, sleepTarget, foodTargetKcal,
        socialScore, socialHasPermission, socialMasterOn, cultureTileState, cachedTempC,
        AppLocalization.currentLanguage,
    ) {
        val tiles = buildHomeModuleTiles(
            snapshot = snapshot,
            enabledModules = enabledIds,
            date = todayIso,
            sleepTargetHours = sleepTarget,
            foodTargetKcal = foodTargetKcal,
            socialScore = socialScore,
            socialHasPermission = socialHasPermission,
            socialMasterOn = socialMasterOn,
            cultureState = cultureTileState,
            cachedWeatherTempC = cachedTempC,
        )
        groupHomeModuleTiles(tiles)
    }
    val urgentActions = remember(snapshot, enabledIds, todayIso, sleepTarget, currentHour) {
        buildNextActions(
            snapshot = snapshot,
            enabledModules = enabledIds,
            date = todayIso,
            maxItems = 2,
            urgentOnly = true,
            sleepTargetHours = sleepTarget,
            hourOfDay = currentHour,
        )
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
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = SpaceSm),
        verticalArrangement = Arrangement.spacedBy(SpaceMd)
    ) {
        // 0. Date line
        item {
            Text(
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", AppLocalization.locale)),
                color = Mist,
                style = MaterialTheme.typography.bodySmall
            )
        }

        // 1. Slim Hero score + streak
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

        // 2. Live enabled module hub (1-tap access above the fold)
        if (moduleGroups.isNotEmpty()) {
            item {
                TodayModuleSection(
                    groups = moduleGroups,
                    onOpen = { route -> onOpen(route.key) }
                )
            }
        }

        // 3. Compact Coach card (deterministic local + optional explicit AI)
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

        // 4. Urgent-only priorities (0–2 items, completely hidden when calm)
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

        // 5. Editorial quote colophon + Customize modules link
        item {
            Column(verticalArrangement = Arrangement.spacedBy(SpaceSm)) {
                if (isEnabled("quotes")) {
                    SectionDivider()
                    TodayQuoteSlot(
                        visible = true,
                        streak = dailyStreak,
                        dailyScore = dailyBreakdown.score,
                        store = store
                    )
                }
                TextButton(
                    onClick = { onOpen(AppRoute.Settings.key) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp), tint = Mist)
                    Spacer(Modifier.width(SpaceSm))
                    Text(tr("Customize modules"), color = Mist, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

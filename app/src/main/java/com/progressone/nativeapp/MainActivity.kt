package com.progressone.nativeapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.moduleEnabled
import com.progressone.nativeapp.reminders.ReminderDestination
import com.progressone.nativeapp.reminders.ReminderDestinationType
import com.progressone.nativeapp.reminders.ReminderScheduler
import com.progressone.nativeapp.ui.*
import com.progressone.nativeapp.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** App shell with typed unified hubs (Today, Body, Mind, Life), TopBar Settings icon, and quick-add FAB. */
class MainActivity : ComponentActivity() {
    private var requestedDestination by mutableStateOf<ReminderDestination?>(null)
    private var requestedRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        captureDestination(intent)
        enableEdgeToEdge()
        setContent {
            val store = remember {
                LocalStore(applicationContext).also { s ->
                    com.progressone.nativeapp.debug.ShowcaseSeeder.maybeSeed(applicationContext, intent, s)
                    AppLocalization.currentLanguage = AppLocalization.resolveLanguage(
                        s.setting("app_language", "system")
                    )
                }
            }
            DisposableEffect(store) { onDispose { store.close() } }
            val revision = store.revision
            val theme = remember(revision) { store.setting("ui_theme", "oled") }
            val langSetting = remember(revision) { store.setting("app_language", "system") }
            val activeLang = AppLocalization.resolveLanguage(langSetting)
            SideEffect {
                if (AppLocalization.currentLanguage != activeLang) {
                    AppLocalization.currentLanguage = activeLang
                }
            }
            ProgressTheme(theme = theme, language = activeLang) {
                NativeRoot(
                    store = store,
                    requestedDestination = requestedDestination,
                    requestedRoute = requestedRoute,
                    onDestinationConsumed = {
                        requestedDestination = null
                        requestedRoute = null
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureDestination(intent)
    }

    private fun captureDestination(intent: Intent?) {
        requestedDestination = ReminderScheduler.destinationFromIntent(intent)
        requestedRoute = intent?.getStringExtra("extra_route")?.takeIf { it.isNotBlank() }
    }
}

@Composable
fun NativeRoot(
    store: LocalStore,
    requestedDestination: ReminderDestination? = null,
    requestedRoute: String? = null,
    onDestinationConsumed: () -> Unit = {}
) {
    val revision = store.revision
    val state = produceState<AppSnapshot?>(initialValue = null, store, revision) {
        value = withContext(Dispatchers.IO) { AppSnapshot.load(store) }
    }
    val snapshot = state.value
    val reduceMotion = remember(revision) { store.setting("reduce_motion", "false") == "true" }
    val enabled: (String) -> Boolean = { store.moduleEnabled(it) }

    var routeKey by rememberSaveable { mutableStateOf(AppRoute.Today.key) }
    var lastTopLevelTabKey by rememberSaveable { mutableStateOf(AppRoute.Today.key) }
    val currentRoute = AppRoute.fromLegacyRoute(routeKey)
    var requestedTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var showQuickAdd by remember { mutableStateOf(false) }

    val navigateTo: (AppRoute) -> Unit = { target ->
        if (AppRoute.isAccessible(target, enabled)) {
            if (currentRoute.isTopLevelTab && !target.isTopLevelTab) {
                lastTopLevelTabKey = currentRoute.key
            } else if (target.isTopLevelTab) {
                lastTopLevelTabKey = target.key
            }
            routeKey = target.key
        }
    }
    val openLegacy: (String) -> Unit = { raw ->
        navigateTo(AppRoute.fromLegacyRoute(raw))
    }
    val navigateBack: () -> Unit = {
        routeKey = if (currentRoute.isTopLevelTab) AppRoute.Today.key else lastTopLevelTabKey
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val onboardingComplete = remember(revision) {
        store.setting("onboarding_complete", "false") == "true"
    }

    LaunchedEffect(onboardingComplete, requestedDestination, requestedRoute) {
        val destination = requestedDestination
        val rawRoute = requestedRoute
        if (!onboardingComplete) {
            routeKey = AppRoute.Onboarding.key
        } else if (destination != null) {
            navigateTo(AppRoute.fromLegacyRoute(destination.route))
            if (destination.type == ReminderDestinationType.TASK) {
                requestedTaskId = destination.id
            }
            onDestinationConsumed()
        } else if (rawRoute != null) {
            openLegacy(rawRoute)
            onDestinationConsumed()
        } else {
            ReminderScheduler.deliverDue(context, store)
        }
    }
    LaunchedEffect(revision) {
        withContext(Dispatchers.IO) {
            ReminderScheduler.reschedule(context, store)
            WidgetUpdater.refreshAll(context)
        }
    }

    // Return to Today if currently viewing a disabled optional module.
    LaunchedEffect(revision, currentRoute) {
        if (onboardingComplete && !AppRoute.isAccessible(currentRoute, enabled)) {
            routeKey = AppRoute.Today.key
        }
    }

    BackHandler(currentRoute != AppRoute.Today && currentRoute != AppRoute.Onboarding) {
        navigateBack()
    }

    val showChrome = currentRoute != AppRoute.Onboarding
    val showBottomBar = showChrome && currentRoute.isTopLevelTab
    val visibleTabs = remember(revision) { AppRoute.visibleTopLevelTabs(enabled) }

    Scaffold(
        containerColor = Night,
        topBar = {
            Surface(color = Night) {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showChrome && !currentRoute.isTopLevelTab) {
                        IconButton(onClick = navigateBack, modifier = Modifier.size(48.dp)) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = tr("Back")
                            )
                        }
                    }
                    if (currentRoute == AppRoute.Today || currentRoute == AppRoute.Onboarding) {
                        BrandArcMark(sizeDp = 22.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Progress",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            " 1%",
                            style = MaterialTheme.typography.titleLarge,
                            color = Ice,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            tr(currentRoute.titleKey),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    if (showBottomBar) {
                        IconButton(
                            onClick = { navigateTo(AppRoute.Settings) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Settings,
                                contentDescription = tr("Settings"),
                                tint = Mist
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(thickness = 0.5.dp, color = OutlineSubtle.copy(alpha = 0.5f))
                    NavigationBar(containerColor = Night, tonalElevation = 0.dp) {
                        val navColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Ice,
                            selectedTextColor = Ice,
                            indicatorColor = AccentWash,
                            unselectedIconColor = Mist,
                            unselectedTextColor = Mist
                        )
                        visibleTabs.forEach { tabRoute ->
                            val isSelected = when (tabRoute) {
                                is AppRoute.Today -> currentRoute is AppRoute.Today
                                is AppRoute.Body -> currentRoute is AppRoute.Body
                                is AppRoute.Mind -> currentRoute is AppRoute.Mind
                                is AppRoute.Life -> currentRoute is AppRoute.Life
                                else -> false
                            }
                            val (icon, label) = when (tabRoute) {
                                is AppRoute.Today -> Icons.Rounded.Home to "Today"
                                is AppRoute.Body -> Icons.Rounded.FitnessCenter to "Body"
                                is AppRoute.Mind -> Icons.Rounded.AutoStories to "Mind"
                                is AppRoute.Life -> Icons.Rounded.CalendarMonth to "Life"
                                else -> Icons.Rounded.Home to "Today"
                            }
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { navigateTo(tabRoute) },
                                icon = { Icon(icon, contentDescription = null) },
                                label = { Text(tr(label)) },
                                colors = navColors
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (showBottomBar) {
                FloatingActionButton(
                    onClick = { showQuickAdd = true },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = Ice,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = tr("Quick add"))
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().background(Night).padding(padding)) {
            if (snapshot == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Ice, modifier = Modifier.size(28.dp))
                }
            } else {
                AnimatedContent(
                    targetState = currentRoute,
                    transitionSpec = {
                        if (reduceMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                        }
                    },
                    label = "app-route"
                ) { selected ->
                    when (selected) {
                        AppRoute.Onboarding -> FirstRunTutorial(store = store, onFinish = {
                            store.setSetting("onboarding_complete", "true")
                            routeKey = AppRoute.Today.key
                        })
                        AppRoute.Settings -> SettingsScreen(
                            store = store,
                            onBack = navigateBack,
                            onReplayTutorial = { routeKey = AppRoute.Onboarding.key }
                        )
                        is AppRoute.Body -> BodyHubScreen(
                            store = store,
                            snapshot = snapshot,
                            isEnabled = enabled,
                            initialTab = selected.initialTab,
                            onOpenLegacy = openLegacy
                        )
                        is AppRoute.Mind -> MindHubScreen(
                            store = store,
                            snapshot = snapshot,
                            isEnabled = enabled,
                            initialTab = selected.initialTab,
                            onOpenLesson = { lessonId -> navigateTo(AppRoute.KnowledgeReader(lessonId)) }
                        )
                        is AppRoute.Life -> LifeHubScreen(
                            store = store,
                            snapshot = snapshot,
                            isEnabled = enabled,
                            initialTab = selected.initialTab,
                            focusTaskId = requestedTaskId,
                            onTaskFocusHandled = { requestedTaskId = null },
                            onOpenRoute = navigateTo
                        )
                        is AppRoute.KnowledgeReader -> KnowledgeReaderScreen(
                            store = store,
                            lessonId = selected.lessonId,
                            onBack = navigateBack,
                            onOpenLesson = { nextId -> navigateTo(AppRoute.KnowledgeReader(nextId)) }
                        )
                        AppRoute.Today -> TodayScreen(
                            store = store,
                            snapshot = snapshot,
                            isEnabled = enabled,
                            onOpen = openLegacy
                        )
                    }
                }
            }
        }
    }

    if (showQuickAdd && showBottomBar) {
        QuickAddSheet(
            enabled = enabled,
            onSelect = navigateTo,
            onDismiss = { showQuickAdd = false }
        )
    }
}

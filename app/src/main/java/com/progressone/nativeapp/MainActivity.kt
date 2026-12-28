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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** App shell with typed routes, 3-tab bottom bar, and unified quick-add FAB. */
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
        withContext(Dispatchers.IO) { ReminderScheduler.reschedule(context, store) }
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

    Scaffold(
        containerColor = Night,
        topBar = {
            Surface(color = Night) {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showChrome && !currentRoute.isTopLevelTab) {
                        IconButton(onClick = navigateBack) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = tr("Back to Home")
                            )
                        }
                    }
                    if (currentRoute == AppRoute.Today || currentRoute == AppRoute.Onboarding) {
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
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Glass, tonalElevation = 0.dp) {
                    NavigationBarItem(
                        selected = currentRoute is AppRoute.Today,
                        onClick = { navigateTo(AppRoute.Today) },
                        icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                        label = { Text(tr("Today")) }
                    )
                    NavigationBarItem(
                        selected = currentRoute is AppRoute.Progress,
                        onClick = { navigateTo(AppRoute.Progress()) },
                        icon = { Icon(Icons.Rounded.BarChart, contentDescription = null) },
                        label = { Text(tr("Progress")) }
                    )
                    NavigationBarItem(
                        selected = currentRoute is AppRoute.Settings,
                        onClick = { navigateTo(AppRoute.Settings) },
                        icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                        label = { Text(tr("Settings")) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (showBottomBar && currentRoute !is AppRoute.Settings) {
                FloatingActionButton(
                    onClick = { showQuickAdd = true },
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
                            onBack = { routeKey = AppRoute.Today.key },
                            onReplayTutorial = { routeKey = AppRoute.Onboarding.key }
                        )
                        is AppRoute.Progress -> ProgressHubScreen(
                            store = store,
                            snapshot = snapshot,
                            isEnabled = enabled,
                            initialTab = selected.initialTab,
                            onOpenRoute = navigateTo
                        )
                        AppRoute.Modules -> ModulesScreen(
                            store = store,
                            snapshot = snapshot,
                            isEnabled = enabled,
                            onOpen = navigateTo
                        )
                        AppRoute.Track -> TrackScreen(
                            store = store,
                            snapshot = snapshot,
                            onChallenges = { navigateTo(AppRoute.Progress(ProgressTab.CHALLENGES)) },
                            showChallenges = enabled("challenges")
                        )
                        AppRoute.Wardrobe -> WardrobeScreen(store, snapshot)
                        AppRoute.Food -> FoodScreen(store, snapshot, openLegacy)
                        AppRoute.School -> SchoolScreen(store, snapshot)
                        AppRoute.Money -> FinanceScreen(store, snapshot)
                        AppRoute.Tasks -> TasksScreen(
                            store = store,
                            snapshot = snapshot,
                            focusTaskId = requestedTaskId,
                            onTaskFocusHandled = { requestedTaskId = null }
                        )
                        AppRoute.Gym -> GymScreen(
                            store = store,
                            snapshot = snapshot,
                            onBack = { routeKey = AppRoute.Today.key },
                            onOpen = openLegacy
                        )
                        AppRoute.Sleep -> SleepScreen(store, snapshot)
                        AppRoute.Lookmax -> LookmaxScreen(store, snapshot, openLegacy)
                        AppRoute.Social -> SocialScreen(store)
                        AppRoute.Culture -> CultureScreen(store)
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

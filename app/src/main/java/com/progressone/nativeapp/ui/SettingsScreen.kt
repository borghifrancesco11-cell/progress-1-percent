package com.progressone.nativeapp.ui

import android.content.Intent
import android.net.Uri
import android.Manifest
import android.os.Build
import android.provider.DocumentsContract
import com.progressone.nativeapp.reminders.ReminderScheduler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.health.connect.client.PermissionController
import com.progressone.nativeapp.ai.AiClient
import com.progressone.nativeapp.ai.AiSettings
import com.progressone.nativeapp.data.AutoBackupScheduler
import com.progressone.nativeapp.data.HealthConnectSync
import com.progressone.nativeapp.data.HealthDataType
import com.progressone.nativeapp.data.InputValidation
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.ModulePreferences
import com.progressone.nativeapp.data.moduleSelected
import com.progressone.nativeapp.data.moduleEnabled
import com.progressone.nativeapp.data.setModuleEnabled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(store: LocalStore, onBack: () -> Unit, onReplayTutorial: () -> Unit = {}) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<Uri?>(null) }
    var importConfirmation by remember { mutableStateOf(false) }
    val uiRevision = store.revision
    var profileName by remember(uiRevision) { mutableStateOf(store.setting("user_name", "")) }
    var profileWeight by remember(uiRevision) { mutableStateOf(store.setting("user_weight_kg", "")) }
    var profileHeight by remember(uiRevision) { mutableStateOf(store.setting("user_height_cm", "")) }
    var profileAge by remember(uiRevision) { mutableStateOf(store.setting("user_age", "")) }
    var profileError by remember { mutableStateOf("") }
    val currentTheme = remember(uiRevision) {
        ThemeCatalog.find(store.setting("ui_theme", "oled")).key
    }
    var reducedMotion by remember(store.revision) { mutableStateOf(store.setting("reduce_motion", "false") == "true") }
    val notificationsEnabled = remember(uiRevision) { store.setting("notifications_enabled", "true") == "true" }
    var notificationPermissionGranted by remember { mutableStateOf(ReminderScheduler.hasPermission(ctx)) }
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()) { granted ->
        notificationPermissionGranted = granted
        if (granted) {
            ReminderScheduler.deliverDue(ctx, store)
            ReminderScheduler.reschedule(ctx, store)
            message = tr("Tracker reminders enabled. Timing may vary with Android battery management.")
        } else message = tr("Notification permission denied. Enable it from Android app settings.")
    }


    val saveBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) scope.launch {
            busy = true
            try {
                withContext(Dispatchers.IO) {
                    ctx.contentResolver.openOutputStream(uri, "w")?.use { stream ->
                        store.exportArchive(stream)
                    } ?: error("Could not write selected file")
                }
                message = tr("ZIP backup exported to the selected location.")
            } catch (e: Exception) { message = e.message ?: tr("Backup export failed") }
            finally { busy = false }
        }
    }
    val openBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) { pendingImport = uri; importConfirmation = true }
    }
    var autoBackupRefresh by remember { mutableIntStateOf(0) }
    val autoBackupEnabled = remember(uiRevision, autoBackupRefresh) {
        store.setting("auto_backup_enabled", "false") == "true"
    }
    val autoBackupTreeUri = remember(uiRevision, autoBackupRefresh) {
        store.setting("auto_backup_tree_uri", "")
    }
    val autoBackupIntervalDays = remember(uiRevision, autoBackupRefresh) {
        store.setting("auto_backup_interval_days", "1")
    }
    val autoBackupLastRun = remember(uiRevision, autoBackupRefresh) {
        store.setting("auto_backup_last_run", "")
    }
    val autoBackupLastError = remember(uiRevision, autoBackupRefresh) {
        store.setting("auto_backup_last_error", "")
    }
    val autoBackupHasPermission = remember(ctx, autoBackupTreeUri, uiRevision, autoBackupRefresh) {
        AutoBackupScheduler.hasValidTreePermission(ctx, autoBackupTreeUri)
    }
    val hcAvailable = remember(ctx) { HealthConnectSync.isAvailable(ctx) }
    var hcGrantedTypes by remember { mutableStateOf<Set<HealthDataType>>(emptySet()) }
    var hcAutoSync by remember(uiRevision) {
        mutableStateOf(store.setting("hc_auto_sync_enabled", "false") == "true")
    }
    LaunchedEffect(hcAvailable, uiRevision) {
        if (hcAvailable) hcGrantedTypes = HealthConnectSync.grantedDataTypes(ctx)
    }
    val hcPermissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        hcGrantedTypes = HealthDataType.entries.filterTo(linkedSetOf()) { it.permission in granted }
        if (hcGrantedTypes.isNotEmpty()) {
            scope.launch {
                busy = true
                val res = withContext(Dispatchers.IO) { HealthConnectSync.syncLastDays(ctx, store) }
                busy = false
                res.onSuccess { r ->
                    message = trf("Synced: %d sleep, %d workouts, %d steps", r.sleepImported, r.workoutsImported, r.todaySteps.toInt())
                }.onFailure { message = it.localizedMessage ?: tr("Health Connect sync failed") }
            }
        } else {
            message = tr("Health Connect permissions not granted.")
        }
    }
    val chooseBackupFolder = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            val previousUri = store.setting("auto_backup_tree_uri", "")
            runCatching {
                ctx.contentResolver.takePersistableUriPermission(uri, flags)
            }
            if (previousUri.isNotBlank() && previousUri != uri.toString()) {
                runCatching {
                    ctx.contentResolver.releasePersistableUriPermission(Uri.parse(previousUri), flags)
                }
            }
            store.setSetting("auto_backup_tree_uri", uri.toString())
            if (AutoBackupScheduler.hasValidTreePermission(ctx, uri.toString())) {
                store.setSetting("auto_backup_last_error", "")
                message = tr("Backup folder selected")
            } else {
                store.setSetting(
                    "auto_backup_last_error",
                    AutoBackupScheduler.PERMISSION_REVOKED_MESSAGE,
                )
                message = tr(AutoBackupScheduler.PERMISSION_REVOKED_MESSAGE)
            }
            AutoBackupScheduler.reschedule(ctx, store)
            autoBackupRefresh++
        }
    }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
        item { PageHeading("CONTROL · TRANSPARENCY", "Settings", "") }
        item {
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("PROFILE & PHYSICAL DATA", Ice)
                Text(tr("Name, weight and height are used to estimate portions, calculate BMI and personalise suggestions."),
                    color = Mist, style = MaterialTheme.typography.bodySmall)
                FormField("Name", profileName, {
                    profileName = it.take(40); profileError = ""
                })
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FormField("Weight (kg)", profileWeight, {
                        profileWeight = it.take(8); profileError = ""
                    }, Modifier.weight(1f))
                    FormField("Height (cm)", profileHeight, {
                        profileHeight = it.take(8); profileError = ""
                    }, Modifier.weight(1f))
                }
                FormField("Age", profileAge, {
                    profileAge = it.take(8); profileError = ""
                })
                val parsedHeight = if (profileHeight.isBlank()) null else InputValidation.parseHeightCm(profileHeight)
                val parsedWeight = if (profileWeight.isBlank()) null else InputValidation.parseWeightKg(profileWeight)
                val parsedAge = if (profileAge.isBlank()) null else InputValidation.parseAgeYears(profileAge)
                if (parsedHeight != null && parsedWeight != null && parsedHeight > 0 && parsedWeight > 0) {
                    val bmi = parsedWeight / ((parsedHeight / 100.0) * (parsedHeight / 100.0))
                    Text("${tr("BMI")} ${"%.1f".format(AppLocalization.locale, bmi)}", color = Mint,
                        style = MaterialTheme.typography.titleSmall)
                }
                if (profileError.isNotBlank()) {
                    Text(profileError, color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall)
                }
                Button(onClick = {
                    val weight = if (profileWeight.isBlank()) null else InputValidation.parseWeightKg(profileWeight)
                    val height = if (profileHeight.isBlank()) null else InputValidation.parseHeightCm(profileHeight)
                    val age = if (profileAge.isBlank()) null else InputValidation.parseAgeYears(profileAge)
                    val error = when {
                        profileWeight.isNotBlank() && weight == null ->
                            trf("Weight must be between %d and %d kg.", InputValidation.MIN_WEIGHT_KG.toInt(), InputValidation.MAX_WEIGHT_KG.toInt())
                        profileHeight.isNotBlank() && height == null ->
                            trf("Height must be between %d and %d cm.", InputValidation.MIN_HEIGHT_CM.toInt(), InputValidation.MAX_HEIGHT_CM.toInt())
                        profileAge.isNotBlank() && age == null ->
                            trf("Age must be between %d and %d years.", InputValidation.MIN_AGE_YEARS.toInt(), InputValidation.MAX_AGE_YEARS.toInt())
                        else -> ""
                    }
                    if (error.isNotBlank()) {
                        profileError = error
                    } else {
                        store.setSetting("user_name", profileName.trim())
                        store.setSetting("user_weight_kg", weight?.toString().orEmpty())
                        store.setSetting("user_height_cm", height?.toString().orEmpty())
                        store.setSetting("user_age", age?.toString().orEmpty())
                        profileError = ""
                        message = tr("Profile saved.")
                    }
                }, Modifier.fillMaxWidth()) { Text(tr("Save profile")) }
            }
        }
        item {
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("DATA & PRIVACY", Mint)
                Text(tr("Local database and photos, no account, no ads. ML Kit may send diagnostic telemetry; photos and AI inference stay on your device."), color = Mist)
                Text(tr("You are responsible for exporting a backup before uninstalling or changing devices."), color = Mist)
                Button(onClick = { saveBackup.launch("progress1-native-backup.zip") },
                    modifier = Modifier.fillMaxWidth(), enabled = !busy) {
                    Icon(Icons.Rounded.FileDownload, null); Spacer(Modifier.width(8.dp)); Text(tr("Export ZIP backup"))
                }
                OutlinedButton(onClick = { openBackup.launch(arrayOf("application/zip", "application/json", "text/plain", "*/*")) },
                    modifier = Modifier.fillMaxWidth(), enabled = !busy) {
                    Icon(Icons.Rounded.FileUpload, null); Spacer(Modifier.width(8.dp)); Text(tr("Import backup / migrate"))
                }
                Text(tr("Imports Progress 1% v5 {progressiOne, progressiLocal}, standalone tracker exports, native JSON backups, and streaming ZIP archives."),
                    style = MaterialTheme.typography.bodySmall, color = Mist)
                val includePhysiqueInBackup = remember(uiRevision) {
                    store.setting("backup_include_physique_photos", "false") == "true"
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Include physique photos in backups"), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            tr("Off by default to keep sensitive progress photos off exported ZIP archives."),
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist,
                        )
                    }
                    Switch(
                        checked = includePhysiqueInBackup,
                        onCheckedChange = { checked ->
                            store.setSetting("backup_include_physique_photos", checked.toString())
                        }
                    )
                }
                val includeLookmaxInBackup = remember(uiRevision) {
                    store.setting("backup_include_lookmax_photos", "false") == "true"
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Include care photos in backups"), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            tr("Off by default to keep private Care & Look photos off exported ZIP archives."),
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist,
                        )
                    }
                    Switch(
                        checked = includeLookmaxInBackup,
                        onCheckedChange = { checked ->
                            store.setSetting("backup_include_lookmax_photos", checked.toString())
                        }
                    )
                }
                SectionDivider()
                Eyebrow("AUTOMATIC BACKUP", Mint)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Automatic backup"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            tr("Automatically saves a ZIP backup to your chosen folder and keeps the latest 5 backups."),
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist,
                        )
                    }
                    Switch(
                        checked = autoBackupEnabled,
                        onCheckedChange = { checked ->
                            store.setSetting("auto_backup_enabled", checked.toString())
                            AutoBackupScheduler.reschedule(ctx, store)
                            autoBackupRefresh++
                            if (checked && !autoBackupHasPermission) {
                                message = tr("Choose a folder to enable automatic backups.")
                            }
                        },
                    )
                }
                when {
                    autoBackupTreeUri.isBlank() -> {
                        Text(
                            "${tr("Folder:")} ${tr("No folder selected")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist,
                        )
                    }
                    autoBackupHasPermission -> {
                        val folderLabel = friendlyAutoBackupFolderLabel(autoBackupTreeUri)
                        val statusText = if (folderLabel.isNotBlank()) {
                            "${tr("Backup folder selected")} ($folderLabel)"
                        } else {
                            tr("Backup folder selected")
                        }
                        Text(
                            "${tr("Folder:")} $statusText",
                            style = MaterialTheme.typography.bodySmall,
                            color = Mint,
                        )
                    }
                    else -> {
                        Text(
                            tr(AutoBackupScheduler.PERMISSION_REVOKED_MESSAGE),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                val lastBackupLabel = if (autoBackupLastRun.isBlank()) tr("Never") else autoBackupLastRun
                Text(
                    "${tr("Last automatic backup:")} $lastBackupLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist,
                )
                val showSeparateError = autoBackupLastError.isNotBlank() &&
                    (autoBackupTreeUri.isBlank() ||
                        autoBackupHasPermission ||
                        autoBackupLastError != AutoBackupScheduler.PERMISSION_REVOKED_MESSAGE)
                if (showSeparateError) {
                    Text(
                        tr(autoBackupLastError),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Text(tr("Backup frequency"), style = MaterialTheme.typography.labelMedium, color = Mist)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = autoBackupIntervalDays != "7",
                        onClick = {
                            store.setSetting("auto_backup_interval_days", "1")
                            AutoBackupScheduler.reschedule(ctx, store)
                            autoBackupRefresh++
                        },
                        label = { Text(tr("Daily")) },
                    )
                    FilterChip(
                        selected = autoBackupIntervalDays == "7",
                        onClick = {
                            store.setSetting("auto_backup_interval_days", "7")
                            AutoBackupScheduler.reschedule(ctx, store)
                            autoBackupRefresh++
                        },
                        label = { Text(tr("Weekly")) },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { chooseBackupFolder.launch(null) },
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.FolderOpen, null)
                        Spacer(Modifier.width(6.dp))
                        Text(tr(if (autoBackupTreeUri.isBlank()) "Choose backup folder" else "Change folder"))
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                busy = true
                                try {
                                    val result = withContext(Dispatchers.IO) {
                                        AutoBackupScheduler.runBackupNow(ctx, store)
                                    }
                                    autoBackupRefresh++
                                    result.fold(
                                        onSuccess = { fileName ->
                                            message = "${tr("Exported backup:")} $fileName"
                                        },
                                        onFailure = { err ->
                                            val errMsg = err.message?.takeIf { it.isNotBlank() }
                                            message = if (errMsg != null) tr(errMsg) else tr("Auto backup failed")
                                        },
                                    )
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = !busy && autoBackupHasPermission,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.FileDownload, null)
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Backup now"))
                    }
                }
            }
        }
        item {
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("APPEARANCE")
                SectionHeading("Theme", "OLED Dark or Light. Mint is the accent.")
                ThemeCatalog.themes.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { item ->
                            val selected = currentTheme == item.key
                            Column(
                                modifier = Modifier.weight(1f)
                                    .border(if (selected) 2.dp else 1.dp,
                                        if (selected) item.accent else item.border,
                                        RoundedCornerShape(20.dp))
                                    .clickable { store.setSetting("ui_theme", item.key) }
                                    .padding(9.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(Modifier.fillMaxWidth().height(49.dp)
                                    .background(item.background, RoundedCornerShape(13.dp)),
                                    contentAlignment = Alignment.CenterStart) {
                                    Row(Modifier.padding(9.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                        Box(Modifier.size(17.dp).background(item.accent, RoundedCornerShape(50)))
                                        Box(Modifier.size(64.dp, 17.dp).background(item.surface, RoundedCornerShape(8.dp)))
                                    }
                                }
                                Text(tr(item.title), style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface)
                                if (selected) Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                    Text(tr("Selected"), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                SectionDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Reduce motion"))
                        Text(tr("Disables page transitions and swipe animations where possible."),
                            style = MaterialTheme.typography.bodySmall, color = Mist)
                    }
                    Switch(checked = reducedMotion, onCheckedChange = {
                        reducedMotion = it
                        store.setSetting("reduce_motion", it.toString())
                    })
                }
            }
        }
        item {
            val currentLangSetting = remember(uiRevision) { store.setting("app_language", "system") }
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("LANGUAGE", Ice)
                SectionHeading("App language", "Choose the interface language. System default follows your Android device language.")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguages.values.forEach { (key, label) ->
                        item(key = key) {
                            FilterChip(
                                selected = currentLangSetting == key,
                                onClick = { store.setSetting("app_language", key) },
                                label = { Text(tr(label)) }
                            )
                        }
                    }
                }
            }
        }
        item {
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("YOUR MODULES · FREE", Mint)
                SectionHeading("Modules", "Show only what you need")
                Text(tr("Turning a module off hides it from the app and Home. It never deletes saved data or photos."),
                    color = Mist, style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        ModulePreferences.all.filter { it.id != ModulePreferences.TRACK && it.id != "today" }
                            .forEach { store.setModuleEnabled(it.id, false) }
                    }, modifier = Modifier.weight(1f)) { Text(tr("Tracker only")) }
                    OutlinedButton(onClick = {
                        ModulePreferences.all.filter { it.id != ModulePreferences.TRACK && it.id != "today" }
                            .forEach { store.setModuleEnabled(it.id, true) }
                    }, modifier = Modifier.weight(1f)) { Text(tr("Enable all")) }
                }
                ModuleToggleGroup(store, ModulePreferences.main.filterNot { it.id == "today" })
            }
        }
        item {
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("WARDROBE OPTIONS")
                Text(tr("These options are available whenever Wardrobe is on. You can keep only clothes, only lists, or both."),
                    color = Mist, style = MaterialTheme.typography.bodySmall)
                ModuleToggleGroup(store, ModulePreferences.wardrobe)
            }
        }
        item {
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("HOME OPTIONS")
                Text(
                    tr("Customize optional Home blocks such as the daily motivational quote."),
                    color = Mist,
                    style = MaterialTheme.typography.bodySmall
                )
                ModuleToggleGroup(store, ModulePreferences.home.filter { it.id == "quotes" })
            }
        }
        item {
            val savedAi = remember(uiRevision) { AiSettings.load(store) }
            var aiEnabled by remember(savedAi) { mutableStateOf(savedAi.enabled) }
            var aiEndpoint by remember(savedAi) { mutableStateOf(savedAi.endpoint) }
            var aiModel by remember(savedAi) { mutableStateOf(savedAi.model) }
            var aiApiKey by remember(savedAi) { mutableStateOf(savedAi.apiKey) }
            var aiTimeout by remember(savedAi) { mutableIntStateOf(savedAi.timeoutSeconds) }
            var showKey by remember { mutableStateOf(false) }
            var aiStatus by remember { mutableStateOf("") }
            var aiTesting by remember { mutableStateOf(false) }

            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("AI ASSISTANT (OPTIONAL)", Ice)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("External AI Coach"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            tr("Off by default. Works with any OpenAI-compatible HTTPS API or local LAN endpoint (Ollama/LM Studio)."),
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist
                        )
                    }
                    Switch(
                        checked = aiEnabled,
                        onCheckedChange = { on ->
                            aiEnabled = on
                            AiSettings.save(store, AiSettings(on, aiEndpoint, aiModel, aiApiKey, aiTimeout))
                        }
                    )
                }
                Text(
                    tr("Only compact daily scores and macros leave the device when you tap Ask AI. API keys are never included in ZIP backups."),
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist
                )
                FormField("Endpoint URL (https:// or LAN http://)", aiEndpoint, { aiEndpoint = it.take(300) })
                FormField("Model name", aiModel, { aiModel = it.take(120) })
                OutlinedTextField(
                    value = aiApiKey,
                    onValueChange = { aiApiKey = it.take(512) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(tr("API key (optional for local LAN)")) },
                    singleLine = true,
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = tr(if (showKey) "Hide API key" else "Show API key")
                            )
                        }
                    },
                    shape = RoundedCornerShape(RadiusSm)
                )
                Text(tr("Timeout"), style = MaterialTheme.typography.labelMedium, color = Mist)
                Row(horizontalArrangement = Arrangement.spacedBy(SpaceSm)) {
                    listOf(15, 25, 45).forEach { sec ->
                        FilterChip(
                            selected = aiTimeout == sec,
                            onClick = { aiTimeout = sec },
                            label = { Text("${sec}s") }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(SpaceSm), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            AiSettings.save(store, AiSettings(aiEnabled, aiEndpoint, aiModel, aiApiKey, aiTimeout))
                            aiStatus = tr("AI settings saved.")
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text(tr("Save AI")) }
                    OutlinedButton(
                        onClick = {
                            val candidate = AiSettings(true, aiEndpoint, aiModel, aiApiKey, aiTimeout)
                            AiSettings.save(store, AiSettings(aiEnabled, aiEndpoint, aiModel, aiApiKey, aiTimeout))
                            scope.launch {
                                aiTesting = true
                                aiStatus = tr("Testing connection…")
                                val res = AiClient.testConnection(candidate)
                                aiTesting = false
                                aiStatus = res.fold(
                                    onSuccess = { it },
                                    onFailure = { it.localizedMessage ?: tr("Connection failed.") }
                                )
                            }
                        },
                        enabled = !aiTesting && aiEndpoint.isNotBlank() && aiModel.isNotBlank(),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text(tr("Test connection")) }
                }
                if (aiStatus.isNotBlank()) {
                    Text(aiStatus, style = MaterialTheme.typography.bodySmall, color = Mint)
                }
            }
        }
        item {
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("HEALTH CONNECT", Mint)
                Text(
                    tr("Read-only smartwatch bridge (Pixel Watch, Galaxy Watch, Garmin, Amazfit, Fitbit via Health Connect)."),
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist
                )
                val lastSync = remember(uiRevision) { store.setting("hc_last_sync", "") }
                val todaySteps = remember(uiRevision) { store.setting("hc_today_steps", "0") }
                val todayActiveKcal = remember(uiRevision) { store.setting("hc_today_active_kcal", "0") }
                val latestRhr = remember(uiRevision) { store.setting("hc_latest_rhr", "") }
                val latestHrv = remember(uiRevision) { store.setting("hc_latest_hrv", "") }
                if (lastSync.isNotBlank()) {
                    val summaryParts = buildList {
                        add("${tr("Last sync")}: $lastSync")
                        add("$todaySteps ${tr("steps")}")
                        if ((todayActiveKcal.toIntOrNull() ?: 0) > 0) add("$todayActiveKcal kcal")
                        if (latestRhr.isNotBlank()) add("RHR $latestRhr bpm")
                        if (latestHrv.isNotBlank()) add("HRV $latestHrv ms")
                    }
                    Text(
                        summaryParts.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = Mint
                    )
                }
                if (!hcAvailable) {
                    Text(
                        tr("Health Connect is not installed or unavailable on this device."),
                        style = MaterialTheme.typography.bodySmall,
                        color = Mist
                    )
                } else {
                    Text(
                        trf("%d / %d data permissions granted", hcGrantedTypes.size, HealthDataType.entries.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = Mist
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(SpaceSm)) {
                        items(HealthDataType.entries.size) { index ->
                            val type = HealthDataType.entries[index]
                            val granted = type in hcGrantedTypes
                            Surface(
                                shape = RoundedCornerShape(RadiusSm),
                                color = if (granted) Mint.copy(alpha = 0.16f) else GlassLight
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (granted) Mint else Mist,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        tr(type.label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (granted) Mint else Mist
                                    )
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("Periodic watch sync (6h)"), style = MaterialTheme.typography.bodyMedium)
                            Text(
                                tr("Runs in the background via Android JobScheduler."),
                                style = MaterialTheme.typography.bodySmall,
                                color = Mist
                            )
                        }
                        Switch(
                            checked = hcAutoSync,
                            onCheckedChange = { on ->
                                hcAutoSync = on
                                store.setSetting("hc_auto_sync_enabled", on.toString())
                                HealthConnectSync.reschedule(ctx, store)
                            }
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(SpaceSm),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (hcGrantedTypes.isNotEmpty()) {
                                    scope.launch {
                                        busy = true
                                        val res = withContext(Dispatchers.IO) { HealthConnectSync.syncLastDays(ctx, store) }
                                        busy = false
                                        res.onSuccess { r ->
                                            message = trf("Synced: %d sleep, %d workouts, %d steps", r.sleepImported, r.workoutsImported, r.todaySteps.toInt())
                                        }.onFailure { message = it.localizedMessage ?: tr("Health Connect sync failed") }
                                    }
                                } else {
                                    hcPermissionLauncher.launch(HealthConnectSync.ALL_PERMISSIONS)
                                }
                            },
                            enabled = !busy,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Sync, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr(if (hcGrantedTypes.isNotEmpty()) "Sync Health Connect" else "Grant permissions"))
                        }
                        if (hcGrantedTypes.isNotEmpty() && hcGrantedTypes.size < HealthDataType.entries.size) {
                            OutlinedButton(
                                onClick = { hcPermissionLauncher.launch(HealthConnectSync.ALL_PERMISSIONS) },
                                enabled = !busy,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(tr("Permissions"))
                            }
                        }
                    }
                }
            }
        }
        item {
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("NOTIFICATIONS")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Tracker and task notifications"), style = MaterialTheme.typography.titleMedium)
                        Text(tr("Local Android reminders for trackers and tasks with a scheduled time."),
                            color = Mist, style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(checked = notificationsEnabled, onCheckedChange = {
                        store.setSetting("notifications_enabled", it.toString())
                        if (it && !ReminderScheduler.hasPermission(ctx) && Build.VERSION.SDK_INT >= 33) {
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    })
                }
                if (notificationsEnabled && !notificationPermissionGranted && Build.VERSION.SDK_INT >= 33) {
                    Button(onClick = { notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                        Text(tr("Allow notifications"))
                    }
                } else if (notificationsEnabled) {
                    Text(tr("Reminders can arrive while the app is closed. Android may delay delivery; exact times are not guaranteed."),
                        color = Mist, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("GETTING STARTED")
                Text(tr("Review the welcome tutorial and learn how to customize your modules."), color = Mist)
                OutlinedButton(onClick = onReplayTutorial, Modifier.fillMaxWidth()) { Text(tr("Replay first-run tutorial")) }
            }
        }
        item {
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("ABOUT PROGRESS 1%")
                Text("Progress 1%", style = MaterialTheme.typography.titleMedium)
                Text(tr("Created by Francesco Borghi"), color = Mint)
                Text(tr("Built with Kotlin, Jetpack Compose and SQLite. No HTML UI, JavaScript or embedded WebView."), color = Mist)
                Text(tr("Garment backgrounds are automatically removed on-device using Google Play services ML Kit. An initial model download may be needed."), color = Mist)
                Text(tr("Challenges work offline. Evidence-backed insights are stored locally; links open in your browser only if you tap them."), color = Mist)
            }
        }
        if (message.isNotBlank()) item {
            FrostCard(Modifier.fillMaxWidth()) { Text(message, color = Mint) }
        }
        if (busy) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        item { TextButton(onClick = onBack) { Text(tr("Back to app")) } }
    }
    if (importConfirmation && pendingImport != null) {
        AlertDialog(onDismissRequest = { importConfirmation = false },
            title = { Text(tr("Import this backup?")) },
            text = { Text(tr("The backup replaces the current local records. Export a copy first if needed. Photos from your backup will be restored.")) },
            confirmButton = {
                TextButton(onClick = {
                    val uri = pendingImport!!
                    importConfirmation = false
                    scope.launch {
                        busy = true
                        try {
                            val result = withContext(Dispatchers.IO) {
                                ctx.contentResolver.openInputStream(uri)?.use { stream ->
                                    store.importBackupOrLegacy(stream)
                                } ?: error("Cannot read file")
                            }
                            message = result
                        } catch (e: Exception) { message = "${tr("Import failed")}: ${e.message}" }
                        finally { busy = false; pendingImport = null }
                    }
                }) { Text(tr("Import & replace")) }
            },
            dismissButton = { TextButton(onClick = { importConfirmation = false; pendingImport = null }) {
                Text(tr("Cancel"))
            } })
    }
}

private fun friendlyAutoBackupFolderLabel(treeUriString: String): String {
    if (treeUriString.isBlank()) return ""
    val docId = runCatching {
        DocumentsContract.getTreeDocumentId(Uri.parse(treeUriString))
    }.getOrNull().orEmpty().trim()
    if (docId.isBlank()) return ""
    return docId.substringAfterLast(':').trim().ifBlank { docId.trimEnd(':') }.take(48)
}

/** A disabled parent hides children but never resets their individual saved choices. */
@Composable
private fun ModuleToggleGroup(store: LocalStore, modules: List<com.progressone.nativeapp.data.AppModule>) {
    modules.forEach { module ->
        val permanent = module.id == ModulePreferences.TRACK
        val selected = store.moduleSelected(module.id)
        val effective = store.moduleEnabled(module.id)
        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tr(module.title), style = MaterialTheme.typography.titleSmall)
                Text(tr(module.description) + if (selected && !effective) " · ${tr("Parent module off")}" else "",
                    color = Mist, style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = selected, enabled = !permanent,
                onCheckedChange = { store.setModuleEnabled(module.id, it) })
        }
    }
}

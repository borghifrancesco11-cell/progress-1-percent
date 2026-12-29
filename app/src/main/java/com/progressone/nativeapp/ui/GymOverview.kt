package com.progressone.nativeapp.ui

import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.progressone.nativeapp.data.GymDefaults
import com.progressone.nativeapp.data.GymWorkoutOcr
import com.progressone.nativeapp.data.HealthConnectSync
import com.progressone.nativeapp.data.LocalCoachEngine
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.WorkoutPlan
import com.progressone.nativeapp.data.WorkoutPlanOcrParser
import com.progressone.nativeapp.data.WorkoutPlanValidator
import com.progressone.nativeapp.data.enabledModuleIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

private val quickWorkoutTypes = listOf(
    "Gym Session",
    "Cardio / Machine",
    "Calisthenics",
    "Upper Body",
    "Lower Body",
    "Full Body"
)

private val quickWorkoutDurations = listOf(20, 30, 45, 60, 90)

@Composable
internal fun GymOverview(
    store: LocalStore,
    snapshot: AppSnapshot,
    @Suppress("UNUSED_PARAMETER") onBack: () -> Unit,
    onOpen: (String) -> Unit,
    onStart: (JSONObject) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val todayIso = LocalDate.now().toString()
    val weekStart = LocalDate.now().minusDays(6).toString()
    val workouts = snapshot.gymWorkouts
    val todayWorkouts = workouts.count { it.optString("date") == todayIso }
    val weekWorkouts = workouts.count { it.optString("date") >= weekStart }
    val totalVolume = workouts.sumOf { workoutVolume(it) }
    val records = remember(workouts) { personalRecords(workouts) }
    val workoutDays = remember(workouts) {
        workouts.map { it.optString("date") }.filter { it >= weekStart }.toSet().size
    }
    val discipline = remember(store.revision) { store.setting("gym_type", "gym") }
    val enabledIds = remember(store.revision) { store.enabledModuleIds() }
    val sleepTarget = remember(store.revision) {
        (store.setting("sleep_target_hours", "8").toDoubleOrNull() ?: 8.0).coerceIn(4.0, 12.0)
    }
    val coachInsight = remember(snapshot, enabledIds, sleepTarget, todayIso) {
        LocalCoachEngine.gym(
            snapshot = snapshot,
            enabledModules = enabledIds,
            sleepTargetHours = sleepTarget,
            date = todayIso,
        )
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var confirmDiscipline by remember { mutableStateOf<String?>(null) }
    var inspectingWorkout by remember { mutableStateOf<JSONObject?>(null) }
    var draftPlan by remember { mutableStateOf<WorkoutPlan?>(null) }
    var planOcrBusy by remember { mutableStateOf(false) }
    var planOcrStatus by remember { mutableStateOf("") }

    // Photo Workout logger state
    var showPhotoLogger by rememberSaveable { mutableStateOf(false) }
    var photoDraftName by rememberSaveable { mutableStateOf("Gym Session") }
    var photoDraftDuration by rememberSaveable { mutableIntStateOf(45) }
    var photoDraftNotes by rememberSaveable { mutableStateOf("") }
    var photoDraftFile by rememberSaveable { mutableStateOf("") }
    var pendingCameraFile by rememberSaveable { mutableStateOf("") }
    var photoStatus by rememberSaveable { mutableStateOf("") }

    fun dismissPhotoLogger(keepSaved: Boolean = false) {
        if (!keepSaved && photoDraftFile.isNotBlank()) {
            store.cleanupUnreferencedPhoto(photoDraftFile)
        }
        photoDraftFile = ""
        photoDraftNotes = ""
        photoStatus = ""
        showPhotoLogger = false
    }

    val photoPreviewFallback = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            scope.launch {
                runCatching { saveGymBitmap(store, bmp) }
                    .onSuccess { saved ->
                        if (photoDraftFile.isNotBlank() && photoDraftFile != saved) {
                            store.cleanupUnreferencedPhoto(photoDraftFile)
                        }
                        photoDraftFile = saved
                        photoStatus = ""
                        showPhotoLogger = true
                    }
                    .onFailure { photoStatus = "Could not save photo: ${it.localizedMessage}" }
            }
        }
    }

    val photoCamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val captured = pendingCameraFile
        pendingCameraFile = ""
        val file = store.photoFile(captured)
        if (ok && captured.isNotBlank() && file != null && file.isFile && file.length() > 0L) {
            if (photoDraftFile.isNotBlank() && photoDraftFile != captured) {
                store.cleanupUnreferencedPhoto(photoDraftFile)
            }
            photoDraftFile = captured
            photoStatus = ""
            showPhotoLogger = true
        } else {
            if (captured.isNotBlank()) store.cleanupUnreferencedPhoto(captured)
            if (ok) photoStatus = "Camera did not return a readable photo."
        }
    }

    val photoGallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                var bmp: Bitmap? = null
                try {
                    bmp = withContext(Dispatchers.IO) { decodeGymUri(context, uri) }
                        ?: error("Could not decode selected photo")
                    val saved = saveGymBitmap(store, bmp)
                    if (photoDraftFile.isNotBlank() && photoDraftFile != saved) {
                        store.cleanupUnreferencedPhoto(photoDraftFile)
                    }
                    photoDraftFile = saved
                    photoStatus = ""
                    showPhotoLogger = true
                } catch (e: Exception) {
                    photoStatus = "Photo error: ${e.localizedMessage}"
                } finally {
                    bmp?.recycle()
                }
            }
        }
    }

    val planOcrGallery = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                planOcrBusy = true
                planOcrStatus = tr("Reading workout sheet…")
                var bmp: Bitmap? = null
                try {
                    bmp = withContext(Dispatchers.IO) { decodeGymUri(context, uri) }
                        ?: error("Could not decode selected photo")
                    val parsed = WorkoutPlanOcrParser.extractFromBitmap(bmp).getOrThrow()
                    if (parsed != null) {
                        planOcrStatus = ""
                        draftPlan = parsed
                    } else {
                        planOcrStatus = tr("No exercises detected on this sheet.")
                    }
                } catch (e: Exception) {
                    planOcrStatus = e.localizedMessage ?: tr("OCR unavailable right now.")
                } finally {
                    planOcrBusy = false
                    bmp?.recycle()
                }
            }
        }
    }

    val planPdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                planOcrBusy = true
                planOcrStatus = tr("Reading PDF plan…")
                try {
                    val displayName = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                                if (c.moveToFirst() && !c.isNull(0)) c.getString(0) else null
                            }
                        }.getOrNull()
                    }
                    val parsed = WorkoutPlanOcrParser.extractFromPdf(context, uri, displayName).getOrThrow()
                    if (parsed != null) {
                        planOcrStatus = ""
                        draftPlan = parsed
                    } else {
                        planOcrStatus = tr("No exercises detected in this PDF.")
                    }
                } catch (e: Exception) {
                    planOcrStatus = e.localizedMessage ?: tr("Could not read PDF.")
                } finally {
                    planOcrBusy = false
                }
            }
        }
    }

    fun launchGymCamera() {
        runCatching {
            val name = "gym_${UUID.randomUUID()}.jpg"
            val file = store.photoFile(name) ?: error("Cannot create photo file")
            file.parentFile?.mkdirs()
            if (!file.exists()) file.createNewFile()
            pendingCameraFile = name
            photoCamera.launch(FileProvider.getUriForFile(context, "${context.packageName}.files", file))
        }.onFailure {
            pendingCameraFile = ""
            runCatching { photoPreviewFallback.launch(null) }
                .onFailure { err -> photoStatus = "Camera unavailable: ${err.localizedMessage}" }
        }
    }

    val heightCm = store.setting("user_height_cm", "").cleanNumber()
    val weightKg = store.setting("user_weight_kg", "").cleanNumber()
    val bmi = if (heightCm > 0 && weightKg > 0) {
        weightKg / ((heightCm / 100.0) * (heightCm / 100.0))
    } else null

    val tabs = listOf(tr("Train"), "${tr("History")} (${workouts.size})", tr("Stats"), tr("Physique"))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Compact Hero Summary
        item {
            FrostCard(Modifier.fillMaxWidth(), highlighted = true) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Eyebrow("TODAY", Mint)
                        Text(
                            text = if (todayWorkouts > 0) trf(if (todayWorkouts == 1) "%d workout done" else "%d workouts done", todayWorkouts) else tr("Ready to train"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Ice
                        )
                        Text(
                            text = "${trf("%d this week", weekWorkouts)} · $workoutDays/7 ${tr("active days")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist
                        )
                        val hcSync = store.setting("hc_last_sync", "")
                        val gbSync = store.setting("gb_last_sync", "")
                        val watchSync = when {
                            gbSync.isNotBlank() && gbSync >= hcSync -> gbSync
                            else -> hcSync
                        }
                        if (watchSync.isNotBlank()) {
                            val steps = store.setting("hc_today_steps", "0").toLongOrNull() ?: 0L
                            val kcal = store.setting("hc_today_active_kcal", "0").toIntOrNull() ?: 0
                            val extras = buildList {
                                if (steps > 0L) add("$steps ${tr("steps")}")
                                if (kcal > 0) add("$kcal kcal")
                            }.joinToString(" · ")
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Watch, contentDescription = null, tint = Mint, modifier = Modifier.size(13.dp))
                                Text(
                                    text = if (extras.isNotBlank()) "${tr("Watch sync")}: $watchSync · $extras"
                                    else "${tr("Watch sync")}: $watchSync",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Mint,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    ProgressRing(workoutDays / 7f, Modifier.size(84.dp), caption = "week", sizeDp = 84.dp)
                }
            }
        }

        // Clean Material 3 Capsule Tab Switcher
        item {
            SegmentedTabRow(
                options = tabs.mapIndexed { index, label -> index to label },
                selected = selectedTab,
                onSelect = { selectedTab = it }
            )
        }

        if (photoStatus.isNotBlank()) {
            item {
                FrostCard(Modifier.fillMaxWidth()) {
                    Text(photoStatus, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        when (selectedTab) {
            0 -> {
                // ---- TAB 0: TRAIN (Clean, fast, uncluttered) ----
                item {
                    FrostCard(Modifier.fillMaxWidth()) {
                        Eyebrow("FASTEST · 1-TAP PHOTO LOG", Mint)
                        Text(
                            tr("Log workout with a photo"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            tr("Snap a machine screen or workout photo to log fast."),
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(onClick = ::launchGymCamera, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Snap Photo"))
                            }
                            OutlinedButton(
                                onClick = { photoGallery.launch("image/*") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Gallery"))
                            }
                        }
                    }
                }

                item {
                    FrostCard(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Eyebrow("LIVE SETS & REST TIMER", Ice)
                                Text(tr("Open Gym"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(tr("Add exercises, weights and rest timer as you go."), style = MaterialTheme.typography.bodySmall, color = Mist)
                            }
                            Spacer(Modifier.width(12.dp))
                            FilledTonalButton(onClick = {
                                onStart(
                                    JSONObject()
                                        .put("id", "open_gym")
                                        .put("name", "Open Gym")
                                        .put("type", discipline)
                                        .put("exercises", JSONArray())
                                )
                            }) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(tr("Start"))
                            }
                        }
                    }
                }

                item {
                    FrostCard(Modifier.fillMaxWidth()) {
                        Eyebrow("PDF · OFFLINE", Ice)
                        Text(tr("Import your workout PDF"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            tr("Extract days, exercises, sets and rest times offline."),
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(SpaceSm)
                        ) {
                            Button(
                                onClick = { planPdfPicker.launch(arrayOf("application/pdf")) },
                                enabled = !planOcrBusy,
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(SpaceXs))
                                Text(if (planOcrBusy) tr("Reading…") else tr("Import PDF plan"))
                            }
                            OutlinedButton(
                                onClick = { planOcrGallery.launch("image/*") },
                                enabled = !planOcrBusy,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.DocumentScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(SpaceXs))
                                Text(tr("Scan photo"))
                            }
                        }
                        if (planOcrStatus.isNotBlank()) {
                            Text(planOcrStatus, style = MaterialTheme.typography.bodySmall, color = Mist)
                        }
                    }
                }

                val savedPlans = snapshot.workoutPlans.mapNotNull { WorkoutPlanValidator.fromJson(it) }
                val activePlanId = store.setting("active_workout_plan_id", "")
                if (savedPlans.isNotEmpty()) {
                    item { SectionHeading(tr("Saved plans"), trf("%d saved", savedPlans.size)) }
                    items(
                        savedPlans.sortedByDescending { it.id == activePlanId },
                        key = { "wp_${it.id}" }
                    ) { plan ->
                        val isActivePlan = plan.id == activePlanId
                        FrostCard(Modifier.fillMaxWidth(), highlighted = isActivePlan) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(SpaceSm)
                                    ) {
                                        Text(plan.name, style = MaterialTheme.typography.titleMedium)
                                        if (isActivePlan) {
                                            Surface(color = AccentWash, shape = RoundedCornerShape(50)) {
                                                Text(
                                                    tr("ACTIVE"),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Ice,
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        "${tr(workoutPlanSourceLabel(plan.source))} · ${trf("%d days", plan.days.size)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Mist,
                                    )
                                }
                                IconButton(
                                    onClick = { draftPlan = plan },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = tr("Review workout plan"), tint = Mist)
                                }
                                IconButton(
                                    onClick = {
                                        store.remove("workout_plan", plan.id)
                                        if (isActivePlan) store.setSetting("active_workout_plan_id", "")
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = tr("Delete plan"), tint = Mist)
                                }
                            }
                            if (!isActivePlan) {
                                OutlinedButton(
                                    onClick = { WorkoutPlanValidator.applyPlanAsTemplates(store, plan) },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(SpaceXs))
                                    Text(tr("Apply plan"))
                                }
                            }
                            plan.days.forEach { day ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(SpaceSm)
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(day.title, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            trf("%d exercises", day.exercises.size),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Mist,
                                        )
                                    }
                                    FilledTonalButton(
                                        onClick = { onStart(WorkoutPlanValidator.dayToGymTemplate(plan.name, day)) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(tr("Start day"))
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeading("Guided templates")
                        Chips(listOf("gym", "calisthenics", "hybrid"), discipline) { chosen ->
                            if (chosen != discipline) confirmDiscipline = chosen
                        }
                    }
                }

                if (snapshot.gymTemplates.isEmpty()) {
                    item {
                        EmptyPanel("No templates", "Load the default templates to start a guided workout.") {
                            GymDefaults.regenerate(store, discipline)
                        }
                    }
                } else {
                    items(snapshot.gymTemplates, key = { "tpl_${it.optString("id")}" }) { template ->
                        val exercises = template.optJSONArray("exercises")?.length() ?: 0
                        val sets = countSets(template)
                        FrostCard(Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        template.optString("name"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        trf("%d exercises · %d sets", exercises, sets),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Mist
                                    )
                                }
                                Button(onClick = { onStart(template) }) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr("Start"))
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // ---- TAB 1: HISTORY (With Workout Photos!) ----
                if (workouts.isEmpty()) {
                    item {
                        EmptyPanel("No workouts logged yet", "Snap a workout photo or start a template from Train.") {
                            selectedTab = 0
                        }
                    }
                } else {
                    items(workouts.sortedByDescending { it.optString("date") }, key = { "wo_${it.optString("id")}" }) { workout ->
                        val photoName = workout.optString("photo")
                        val thumb = gymPhotoAsync(store.photoFile(photoName), 280)
                        val vol = workoutVolume(workout).roundToInt()
                        val note = workout.optString("notes")
                        FrostCard(
                            Modifier.fillMaxWidth(),
                            onClick = { inspectingWorkout = workout }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (thumb != null) {
                                    Image(
                                        thumb.asImageBitmap(),
                                        contentDescription = "Workout photo",
                                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = GlassLight,
                                        modifier = Modifier.size(64.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.FitnessCenter, null, Modifier.size(28.dp), tint = Mint)
                                        }
                                    }
                                }
                                Column(Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            workout.optString("name", "Workout"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (photoName.isNotBlank()) {
                                            Spacer(Modifier.width(6.dp))
                                            Surface(shape = RoundedCornerShape(4.dp), color = Mint.copy(alpha = 0.2f)) {
                                                Text(
                                                    tr(" PHOTO "),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Mint,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        if (HealthConnectSync.isWatchEntry(workout)) {
                                            Spacer(Modifier.width(6.dp))
                                            Surface(shape = RoundedCornerShape(RadiusSm), color = Ice.copy(alpha = 0.16f)) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Watch, contentDescription = null, tint = Ice, modifier = Modifier.size(11.dp))
                                                    Text(tr(HealthConnectSync.watchSourceLabel(workout)), style = MaterialTheme.typography.labelSmall, color = Ice)
                                                }
                                            }
                                        }
                                    }
                                    val volSuffix = if (vol > 0) " · $vol kg" else ""
                                    val distSuffix = workout.optDouble("distanceKm", 0.0)
                                        .takeIf { it.isFinite() && it > 0.0 }
                                        ?.let { " · %.2f km".format(Locale.US, it) }.orEmpty()
                                    val kcalSuffix = workout.optDouble("activeKcal", 0.0)
                                        .takeIf { it.isFinite() && it > 0.0 }
                                        ?.let { " · ${it.roundToInt()} kcal" }.orEmpty()
                                    Text(
                                        "${formatWorkoutDate(workout.optString("date"))} · ${workout.optInt("duration", 0)} min$volSuffix$distSuffix$kcalSuffix",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Mist
                                    )
                                    if (note.isNotBlank()) {
                                        Text(
                                            note,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Ice,
                                            maxLines = 1
                                        )
                                    }
                                }
                                IconButton(onClick = { store.remove("gym_workout", workout.optString("id")) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete workout", tint = Mist, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // ---- TAB 2: STATS & PRs (Focused analytics without cluttering Train) ----
                item {
                    CoachCard(
                        insight = coachInsight,
                        onAction = { route ->
                            if (route == "gym") selectedTab = 0 else onOpen(route)
                        }
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SmallStat("SESSIONS", "${workouts.size}", Modifier.weight(1f), Ice)
                        SmallStat("THIS WEEK", "$weekWorkouts", Modifier.weight(1f), Mint)
                        SmallStat("VOLUME", "${totalVolume.roundToInt()} kg", Modifier.weight(1f), Lavender)
                    }
                }

                item {
                    if (heightCm > 0 && weightKg > 0 && bmi != null) {
                        FrostCard(Modifier.fillMaxWidth()) {
                            Eyebrow("PHYSICAL PROFILE", Mint)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                SmallStat("WEIGHT", "%.1f kg".format(Locale.US, weightKg), Modifier.weight(1f), Ice)
                                SmallStat("HEIGHT", "${heightCm.roundToInt()} cm", Modifier.weight(1f), Mint)
                                SmallStat("BMI", "%.1f".format(Locale.US, bmi), Modifier.weight(1f), Lavender)
                            }
                        }
                    } else {
                        FrostCard(Modifier.fillMaxWidth()) {
                            Eyebrow("PHYSICAL PROFILE", Mist)
                            Text(
                                tr("Add weight and height in Settings for BMI."),
                                color = Mist,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                item { SectionHeading("Personal records") }
                if (records.isEmpty()) {
                    item {
                        FrostCard(Modifier.fillMaxWidth()) {
                            Text(tr("Log weighted sets to track personal bests."), color = Mist, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                } else {
                    item {
                        FrostCard(Modifier.fillMaxWidth()) {
                            records.forEach { (name, weight) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        "%.1f kg".format(Locale.US, weight),
                                        color = Mint,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    GymPhysiqueSection(
                        store = store,
                        snapshot = snapshot,
                        discipline = discipline,
                        onOpenSettings = { onOpen("settings") },
                        onPlanDraftReady = { draftPlan = it },
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    // ---- 1-Tap Photo Workout Sheet ----
    if (showPhotoLogger) {
        var ocrBusy by remember(photoDraftFile) { mutableStateOf(false) }
        var ocrHint by remember(photoDraftFile) { mutableStateOf("") }
        BottomSheetFrame("Photo Workout", { dismissPhotoLogger(keepSaved = false) }) {
            val preview = gymPhotoAsync(store.photoFile(photoDraftFile), 800)
            if (preview != null) {
                Image(
                    preview.asImageBitmap(),
                    contentDescription = "Workout photo preview",
                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = ::launchGymCamera, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.CameraAlt, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Retake"))
                }
                OutlinedButton(onClick = { photoGallery.launch("image/*") }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.PhotoLibrary, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Gallery"))
                }
            }
            if (preview != null) {
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            ocrBusy = true
                            ocrHint = tr("Reading display…")
                            val res = GymWorkoutOcr.extractFromBitmap(preview)
                            ocrBusy = false
                            res.onSuccess { metrics ->
                                if (metrics.hasAny) {
                                    metrics.durationMinutes?.let { photoDraftDuration = it }
                                    if (metrics.summaryNote.isNotBlank() && !photoDraftNotes.contains(metrics.summaryNote)) {
                                        photoDraftNotes = listOf(photoDraftNotes.trim(), metrics.summaryNote)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · ")
                                            .take(160)
                                    }
                                    ocrHint = metrics.summaryNote
                                } else {
                                    ocrHint = tr("No duration, km or kcal found on photo.")
                                }
                            }.onFailure {
                                ocrHint = tr("OCR unavailable right now.")
                            }
                        }
                    },
                    enabled = !ocrBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.DocumentScanner, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (ocrBusy) tr("Reading display…") else tr("Read display (OCR)"))
                }
                if (ocrHint.isNotBlank()) {
                    Text(ocrHint, style = MaterialTheme.typography.bodySmall, color = Mint)
                }
            }
            Text(tr("Workout type"), style = MaterialTheme.typography.labelMedium, color = Mist)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(quickWorkoutTypes) { kind ->
                    FilterChip(
                        selected = photoDraftName == kind,
                        onClick = { photoDraftName = kind },
                        label = { Text(tr(kind)) }
                    )
                }
            }
            FormField("Title", photoDraftName, { photoDraftName = it.take(60) })
            Text(tr("Duration"), style = MaterialTheme.typography.labelMedium, color = Mist)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                quickWorkoutDurations.forEach { mins ->
                    FilterChip(
                        selected = photoDraftDuration == mins,
                        onClick = { photoDraftDuration = mins },
                        label = { Text("${mins}m") }
                    )
                }
            }
            FormField("Notes (optional — e.g. 5 km run, PR, machine load)", photoDraftNotes, { photoDraftNotes = it.take(160) })
            Button(
                onClick = {
                    val startTimeStr = LocalTime.now().minusMinutes(photoDraftDuration.toLong())
                        .format(DateTimeFormatter.ofPattern("HH:mm", Locale.US))
                    val record = LocalStore.obj(
                        "name" to photoDraftName.trim().ifBlank { "Photo Workout" },
                        "date" to todayIso,
                        "startTime" to startTimeStr,
                        "duration" to photoDraftDuration,
                        "exercises" to JSONArray()
                    ).apply {
                        if (photoDraftFile.isNotBlank()) put("photo", photoDraftFile)
                        if (photoDraftNotes.isNotBlank()) put("notes", photoDraftNotes.trim())
                    }
                    if (store.put("gym_workout", record)) {
                        dismissPhotoLogger(keepSaved = true)
                        selectedTab = 1
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = photoDraftName.isNotBlank()
            ) {
                Icon(Icons.Rounded.Check, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Save workout"))
            }
        }
    }

    // ---- Workout Detail Inspector (Photo + Sets + Notes) ----
    inspectingWorkout?.let { workout ->
        BottomSheetFrame(workout.optString("name", "Workout"), { inspectingWorkout = null }) {
            val photoName = workout.optString("photo")
            val fullImg = gymPhotoAsync(store.photoFile(photoName), 1000)
            if (fullImg != null) {
                Image(
                    fullImg.asImageBitmap(),
                    contentDescription = tr("Workout photo"),
                    modifier = Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            val vol = workoutVolume(workout).roundToInt()
            val distSuffix = workout.optDouble("distanceKm", 0.0)
                .takeIf { it.isFinite() && it > 0.0 }
                ?.let { " · %.2f km".format(Locale.US, it) }.orEmpty()
            val kcalSuffix = workout.optDouble("activeKcal", 0.0)
                .takeIf { it.isFinite() && it > 0.0 }
                ?.let { " · ${it.roundToInt()} kcal" }.orEmpty()
            if (HealthConnectSync.isWatchEntry(workout)) {
                Surface(shape = RoundedCornerShape(RadiusSm), color = Ice.copy(alpha = 0.16f)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Watch, contentDescription = null, tint = Ice, modifier = Modifier.size(14.dp))
                        Text(tr(HealthConnectSync.watchSourceLabel(workout)), style = MaterialTheme.typography.labelSmall, color = Ice)
                    }
                }
            }
            Text(
                "${formatWorkoutDate(workout.optString("date"))} · ${workout.optInt("duration", 0)} min" +
                    (if (vol > 0) " · $vol kg ${tr("volume")}" else "") + distSuffix + kcalSuffix,
                color = Mint,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            val note = workout.optString("notes")
            if (note.isNotBlank()) {
                Text(note, color = Ice, style = MaterialTheme.typography.bodyMedium)
            }
            val exArr = workout.optJSONArray("exercises") ?: JSONArray()
            for (i in 0 until exArr.length()) {
                val ex = exArr.optJSONObject(i) ?: continue
                val sets = ex.optJSONArray("sets") ?: JSONArray()
                val doneCount = (0 until sets.length()).count { sets.optJSONObject(it)?.optBoolean("done") == true }
                Text(
                    "• ${ex.optString("name")} ($doneCount/${sets.length()} ${tr("sets")})",
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist
                )
            }
        }
    }

    draftPlan?.let { pending ->
        GymWorkoutPlanSheet(
            store = store,
            initialPlan = pending,
            onSaved = {
                draftPlan = null
                selectedTab = 0
            },
            onDismiss = { draftPlan = null },
        )
    }

    confirmDiscipline?.let { chosen ->
        AlertDialog(
            onDismissRequest = { confirmDiscipline = null },
            title = { Text(trf("Load %s templates?", tr(chosen))) },
            text = { Text(tr("Default templates will be replaced. Workout history, photos and records are kept.")) },
            confirmButton = {
                TextButton(onClick = {
                    GymDefaults.regenerate(store, chosen)
                    confirmDiscipline = null
                }) { Text(tr("Load defaults")) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDiscipline = null }) { Text(tr("Cancel")) }
            }
        )
    }
}

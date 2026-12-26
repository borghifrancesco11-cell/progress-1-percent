package com.progressone.nativeapp.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.runtime.saveable.Saver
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
import androidx.exifinterface.media.ExifInterface
import com.progressone.nativeapp.data.GymDefaults
import com.progressone.nativeapp.data.LocalCoachEngine
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.enabledModuleIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

internal data class GymSet(val reps: Int, val weight: Double, val done: Boolean)
internal data class GymExercise(val name: String, val rest: Int, val bodyweight: Boolean, val sets: List<GymSet>)

/** The complete active-session state that must survive configuration changes. */
internal data class GymSessionState(
    val templateJson: String,
    val exercises: List<GymExercise>,
    val elapsedSeconds: Int,
    val restRemaining: Int,
    val photo: String = ""
)

/**
 * JSON-only codec for the active workout. Keeping this independent of Compose and Android
 * makes the saveable state easy to verify and prevents accidental loss of set progress.
 */
internal object GymSessionStateCodec {
    fun encode(state: GymSessionState): String = JSONObject().apply {
        put("template", state.templateJson)
        put("elapsedSeconds", state.elapsedSeconds)
        put("restRemaining", state.restRemaining)
        if (state.photo.isNotBlank()) put("photo", state.photo)
        put("exercises", JSONArray().apply {
            state.exercises.forEach { exercise ->
                put(JSONObject().apply {
                    put("name", exercise.name)
                    put("rest", exercise.rest)
                    put("bodyweight", exercise.bodyweight)
                    put("sets", JSONArray().apply {
                        exercise.sets.forEach { set ->
                            put(JSONObject().apply {
                                put("reps", set.reps)
                                put("weight", set.weight)
                                put("done", set.done)
                            })
                        }
                    })
                })
            }
        })
    }.toString()

    fun decode(encoded: String): GymSessionState? = runCatching {
        val root = JSONObject(encoded)
        val templateJson = root.getString("template")
        JSONObject(templateJson)
        val exerciseArray = root.optJSONArray("exercises") ?: JSONArray()
        val exercises = (0 until exerciseArray.length()).mapNotNull { exerciseIndex ->
            val exercise = exerciseArray.optJSONObject(exerciseIndex) ?: return@mapNotNull null
            val setArray = exercise.optJSONArray("sets") ?: JSONArray()
            GymExercise(
                name = exercise.optString("name", "Exercise"),
                rest = exercise.optInt("rest", 90).coerceAtLeast(0),
                bodyweight = exercise.optBoolean("bodyweight", false),
                sets = (0 until setArray.length()).mapNotNull { setIndex ->
                    val set = setArray.optJSONObject(setIndex) ?: return@mapNotNull null
                    GymSet(
                        reps = set.optInt("reps", 10),
                        weight = set.optDouble("weight", 0.0),
                        done = set.optBoolean("done", false)
                    )
                }
            )
        }
        GymSessionState(
            templateJson = templateJson,
            exercises = exercises,
            elapsedSeconds = root.optInt("elapsedSeconds", 0).coerceAtLeast(0),
            restRemaining = root.optInt("restRemaining", 0).coerceAtLeast(0),
            photo = root.optString("photo", "")
        )
    }.getOrNull()
}

private class GymSessionHolder(initialState: GymSessionState?) {
    var state by mutableStateOf(initialState)
}

private val gymSessionSaver = Saver<GymSessionHolder, String>(
    save = { holder -> holder.state?.let { GymSessionStateCodec.encode(it) } ?: "" },
    restore = { encoded ->
        GymSessionHolder(
            if (encoded.isBlank()) null else GymSessionStateCodec.decode(encoded)
        )
    }
)

private val quickWorkoutTypes = listOf(
    "Gym Session",
    "Cardio / Machine",
    "Calisthenics",
    "Upper Body",
    "Lower Body",
    "Full Body"
)

private val quickWorkoutDurations = listOf(20, 30, 45, 60, 90)

/** Gym & calisthenics — clean 3-tab layout (Train, History, Stats & PRs) + 1-tap Photo Workout. */
@Composable
fun GymScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    onBack: () -> Unit,
    onOpen: (String) -> Unit = {},
) {
    LaunchedEffect(Unit) { GymDefaults.seedIfEmpty(store) }
    val sessionHolder = rememberSaveable(saver = gymSessionSaver) {
        GymSessionHolder(null)
    }
    val activeState = sessionHolder.state
    val activeTemplate = activeState?.let { state ->
        runCatching { JSONObject(state.templateJson) }.getOrNull()
    }
    if (activeState != null && activeTemplate != null) {
        GymSession(
            store = store,
            state = activeState,
            onStateChange = { sessionHolder.state = it },
            onExit = { sessionHolder.state = null }
        )
    } else {
        GymOverview(
            store = store,
            snapshot = snapshot,
            onBack = onBack,
            onOpen = onOpen,
            onStart = { template ->
                sessionHolder.state = GymSessionState(
                    templateJson = template.toString(),
                    exercises = parseExercises(template),
                    elapsedSeconds = 0,
                    restRemaining = 0
                )
            }
        )
    }
}

@Composable
private fun GymOverview(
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

    val tabs = listOf("Train", "History (${workouts.size})", "Stats & PRs")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageHeading("TRAIN & PROGRESS", "Gym", "Quick photo check-in, templates or free session")
        }

        // Compact Hero Summary
        item {
            FrostCard(Modifier.fillMaxWidth(), highlighted = true) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Eyebrow("TODAY", Mint)
                        Text(
                            text = if (todayWorkouts > 0) "$todayWorkouts workout${if (todayWorkouts == 1) "" else "s"} done" else "Ready to train",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Ice
                        )
                        Text(
                            text = "$weekWorkouts this week · ${workoutDays}/7 active days",
                            style = MaterialTheme.typography.bodySmall,
                            color = Mist
                        )
                    }
                    ProgressRing(workoutDays / 7f, Modifier.size(84.dp), caption = "week", sizeDp = 84.dp)
                }
            }
        }

        // Clean 3-Tab Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GlassLight, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEachIndexed { index, label ->
                    val selected = selectedTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (selected) Ice.copy(alpha = 0.22f) else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedTab = index }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Ice else Mist,
                            maxLines = 1
                        )
                    }
                }
            }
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
                            "Log workout with a photo",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Snap a machine screen, workout sheet, gym whiteboard or post-workout photo to record today's session in seconds.",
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
                                Text("Snap Photo")
                            }
                            OutlinedButton(
                                onClick = { photoGallery.launch("image/*") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Gallery")
                            }
                        }
                    }
                }

                item {
                    FrostCard(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Eyebrow("LIVE SETS & REST TIMER", Ice)
                                Text("Open Gym", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text("Add exercises, weights and rest timer as you go.", style = MaterialTheme.typography.bodySmall, color = Mist)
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
                                Text("Start")
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeading("Guided templates", "Switch style anytime")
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
                                        "$exercises exercises · $sets sets",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Mist
                                    )
                                }
                                Button(onClick = { onStart(template) }) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Start")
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
                                                    " PHOTO ",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Mint,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    val volSuffix = if (vol > 0) " · $vol kg" else ""
                                    Text(
                                        "${formatWorkoutDate(workout.optString("date"))} · ${workout.optInt("duration", 0)} min$volSuffix",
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

            else -> {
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
                                "Add weight and height in Settings → Profile to see BMI and recovery calibration.",
                                color = Mist,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                item { SectionHeading("Personal records", "Best completed weight per exercise") }
                if (records.isEmpty()) {
                    item {
                        FrostCard(Modifier.fillMaxWidth()) {
                            Text("Complete weighted sets in a session to record your personal bests.", color = Mist, style = MaterialTheme.typography.bodySmall)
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
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    // ---- 1-Tap Photo Workout Sheet ----
    if (showPhotoLogger) {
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
                    Text("Retake")
                }
                OutlinedButton(onClick = { photoGallery.launch("image/*") }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.PhotoLibrary, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Gallery")
                }
            }
            Text("Workout type", style = MaterialTheme.typography.labelMedium, color = Mist)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(quickWorkoutTypes) { kind ->
                    FilterChip(
                        selected = photoDraftName == kind,
                        onClick = { photoDraftName = kind },
                        label = { Text(kind) }
                    )
                }
            }
            FormField("Title", photoDraftName, { photoDraftName = it.take(60) })
            Text("Duration", style = MaterialTheme.typography.labelMedium, color = Mist)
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
                    val record = LocalStore.obj(
                        "name" to photoDraftName.trim().ifBlank { "Photo Workout" },
                        "date" to todayIso,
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
                Text("Save workout")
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
                    contentDescription = "Workout photo",
                    modifier = Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            val vol = workoutVolume(workout).roundToInt()
            Text(
                "${formatWorkoutDate(workout.optString("date"))} · ${workout.optInt("duration", 0)} min" +
                    if (vol > 0) " · $vol kg volume" else "",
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
                    "• ${ex.optString("name")} ($doneCount/${sets.length()} sets)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist
                )
            }
        }
    }

    confirmDiscipline?.let { chosen ->
        AlertDialog(
            onDismissRequest = { confirmDiscipline = null },
            title = { Text("Load $chosen templates?") },
            text = { Text("Default templates will be replaced. Workout history, photos and records are kept.") },
            confirmButton = {
                TextButton(onClick = {
                    GymDefaults.regenerate(store, chosen)
                    confirmDiscipline = null
                }) { Text("Load defaults") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDiscipline = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun GymSession(
    store: LocalStore,
    state: GymSessionState,
    onStateChange: (GymSessionState) -> Unit,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val template = remember(state.templateJson) {
        runCatching { JSONObject(state.templateJson) }.getOrNull()
    }
    val templateName = template?.optString("name", "Workout") ?: "Workout"
    var workingState by remember { mutableStateOf(state) }
    var pendingSessionCamera by rememberSaveable { mutableStateOf("") }

    fun publish(updated: GymSessionState) {
        workingState = updated
        onStateChange(updated)
    }

    fun discardAndExit() {
        if (workingState.photo.isNotBlank()) {
            store.cleanupUnreferencedPhoto(workingState.photo)
        }
        onExit()
    }

    val sessionCameraFallback = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp ->
        if (bmp != null) {
            scope.launch {
                runCatching { saveGymBitmap(store, bmp) }.onSuccess { saved ->
                    if (workingState.photo.isNotBlank() && workingState.photo != saved) {
                        store.cleanupUnreferencedPhoto(workingState.photo)
                    }
                    publish(workingState.copy(photo = saved))
                }
            }
        }
    }

    val sessionCamera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val captured = pendingSessionCamera
        pendingSessionCamera = ""
        val file = store.photoFile(captured)
        if (ok && captured.isNotBlank() && file != null && file.isFile && file.length() > 0L) {
            if (workingState.photo.isNotBlank() && workingState.photo != captured) {
                store.cleanupUnreferencedPhoto(workingState.photo)
            }
            publish(workingState.copy(photo = captured))
        } else if (captured.isNotBlank()) {
            store.cleanupUnreferencedPhoto(captured)
        }
    }

    fun snapSessionPhoto() {
        runCatching {
            val name = "gym_${UUID.randomUUID()}.jpg"
            val file = store.photoFile(name) ?: error("Cannot create photo file")
            file.parentFile?.mkdirs()
            if (!file.exists()) file.createNewFile()
            pendingSessionCamera = name
            sessionCamera.launch(FileProvider.getUriForFile(context, "${context.packageName}.files", file))
        }.onFailure {
            pendingSessionCamera = ""
            runCatching { sessionCameraFallback.launch(null) }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            publish(workingState.copy(elapsedSeconds = workingState.elapsedSeconds + 1))
        }
    }
    LaunchedEffect(workingState.restRemaining) {
        val remaining = workingState.restRemaining
        if (remaining > 0) {
            delay(1000)
            publish(workingState.copy(restRemaining = (remaining - 1).coerceAtLeast(0)))
        }
    }
    var confirmExit by remember { mutableStateOf(false) }
    fun requestExit() {
        val hasProgress = workingState.exercises.any { ex -> ex.sets.any { it.done } } ||
            workingState.photo.isNotBlank()
        if (hasProgress) confirmExit = true else discardAndExit()
    }
    BackHandler { requestExit() }
    if (confirmExit) AlertDialog(
        onDismissRequest = { confirmExit = false },
        title = { Text("Discard this workout?") },
        text = { Text("Completed sets and the attached photo of this session will be lost. Use Finish workout to save it.") },
        confirmButton = {
            TextButton(onClick = { confirmExit = false; discardAndExit() }) { Text("Discard") }
        },
        dismissButton = { TextButton(onClick = { confirmExit = false }) { Text("Keep training") } }
    )

    val exercises = workingState.exercises
    val elapsedSeconds = workingState.elapsedSeconds
    val restRemaining = workingState.restRemaining
    val totalSets = exercises.sumOf { it.sets.size }
    val doneSets = exercises.sumOf { exercise -> exercise.sets.count { it.done } }
    val volume = exercises.sumOf { exercise -> exercise.sets.filter { it.done }.sumOf { it.reps * it.weight } }
    var showAddExercise by remember { mutableStateOf(false) }

    fun addSet(exIndex: Int) {
        val updatedExercises = workingState.exercises.mapIndexed { i, exercise ->
            if (i != exIndex) exercise else {
                val templateSet = exercise.sets.lastOrNull() ?: GymSet(reps = 10, weight = 0.0, done = false)
                exercise.copy(sets = exercise.sets + templateSet.copy(done = false))
            }
        }
        publish(workingState.copy(exercises = updatedExercises))
    }

    fun toggle(exIndex: Int, setIndex: Int) {
        val updatedExercises = workingState.exercises.mapIndexed { i, exercise ->
            if (i != exIndex) exercise else exercise.copy(
                sets = exercise.sets.mapIndexed { j, set ->
                    if (j != setIndex) set else set.copy(done = !set.done)
                }
            )
        }
        val nowDone = updatedExercises[exIndex].sets[setIndex].done
        publish(
            workingState.copy(
                exercises = updatedExercises,
                restRemaining = if (nowDone) updatedExercises[exIndex].rest else workingState.restRemaining
            )
        )
    }

    fun adjust(exIndex: Int, setIndex: Int, delta: Double) {
        val updatedExercises = workingState.exercises.mapIndexed { i, exercise ->
            if (i != exIndex) exercise else exercise.copy(
                sets = exercise.sets.mapIndexed { j, set ->
                    if (j != setIndex) set else set.copy(weight = (set.weight + delta).coerceAtLeast(0.0))
                }
            )
        }
        publish(workingState.copy(exercises = updatedExercises))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = ::requestExit) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close session")
                }
                Column(Modifier.weight(1f)) {
                    Text(templateName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "${elapsedSeconds / 60}:${"%02d".format(elapsedSeconds % 60)} elapsed · $doneSets/$totalSets sets",
                        style = MaterialTheme.typography.bodySmall,
                        color = Mist
                    )
                }
                IconButton(onClick = ::snapSessionPhoto) {
                    Icon(
                        Icons.Rounded.CameraAlt,
                        contentDescription = "Attach workout photo",
                        tint = if (workingState.photo.isNotBlank()) Mint else Ice
                    )
                }
                Text(
                    "${volume.roundToInt()} kg",
                    style = MaterialTheme.typography.titleMedium,
                    color = Mint,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (workingState.photo.isNotBlank()) {
            item {
                val sessionBmp = gymPhotoAsync(store.photoFile(workingState.photo), 600)
                if (sessionBmp != null) {
                    Image(
                        sessionBmp.asImageBitmap(),
                        contentDescription = "Attached workout photo",
                        modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        item {
            LinearProgressIndicator(
                progress = { if (totalSets == 0) 0f else doneSets.toFloat() / totalSets },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = Mint,
                trackColor = GlassLight
            )
        }

        item {
            AnimatedVisibility(visible = restRemaining > 0) {
                FrostCard(Modifier.fillMaxWidth(), highlighted = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = Ice)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Rest · ${restRemaining}s", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Breathe, then start the next set.", style = MaterialTheme.typography.bodySmall, color = Mist)
                        }
                        TextButton(onClick = { publish(workingState.copy(restRemaining = 0)) }) { Text("Skip") }
                    }
                }
            }
        }

        exercises.forEachIndexed { exIndex, exercise ->
            item(key = "ex_$exIndex") {
                FrostCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            exercise.name,
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(color = GlassLight, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                "rest ${exercise.rest}s",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Mist
                            )
                        }
                    }
                    exercise.sets.forEachIndexed { setIndex, set ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Set ${setIndex + 1}",
                                Modifier.width(54.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = Mist
                            )
                            Text(
                                "${set.reps} reps",
                                Modifier.width(66.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (exercise.bodyweight) {
                                Text("bodyweight", Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = Mist)
                            } else {
                                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { adjust(exIndex, setIndex, -2.5) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease weight", modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        "%.1f kg".format(Locale.US, set.weight),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    IconButton(
                                        onClick = { adjust(exIndex, setIndex, 2.5) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Increase weight", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            IconButton(onClick = { toggle(exIndex, setIndex) }) {
                                Icon(
                                    imageVector = if (set.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (set.done) "Set done" else "Mark set done",
                                    tint = if (set.done) Mint else Mist
                                )
                            }
                        }
                    }
                    TextButton(
                        onClick = { addSet(exIndex) },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add set")
                    }
                }
            }
        }

        if (exercises.isEmpty()) {
            item {
                EmptyPanel("Open Gym ready", "Add an exercise or attach a workout photo above.") {
                    showAddExercise = true
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { showAddExercise = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add exercise")
            }
        }

        item {
            Button(
                onClick = {
                    val record = LocalStore.obj(
                        "name" to templateName,
                        "date" to LocalDate.now().toString(),
                        "duration" to (elapsedSeconds / 60).coerceAtLeast(1),
                        "exercises" to JSONArray().apply {
                            exercises.forEach { exercise ->
                                put(JSONObject().apply {
                                    put("name", exercise.name)
                                    put("sets", JSONArray().apply {
                                        exercise.sets.forEach { set ->
                                            put(JSONObject().apply {
                                                put("reps", set.reps)
                                                put("weight", set.weight)
                                                put("done", set.done)
                                            })
                                        }
                                    })
                                })
                            }
                        }
                    ).apply {
                        if (workingState.photo.isNotBlank()) put("photo", workingState.photo)
                    }
                    store.put("gym_workout", record)
                    onExit()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = doneSets > 0 || workingState.photo.isNotBlank()
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Finish workout")
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAddExercise) {
        var exName by remember { mutableStateOf("") }
        var setsText by remember { mutableStateOf("3") }
        var repsText by remember { mutableStateOf("10") }
        var weightText by remember { mutableStateOf("20") }
        var restText by remember { mutableStateOf("90") }
        var isBodyweight by remember { mutableStateOf(false) }
        BottomSheetFrame("Add exercise", { showAddExercise = false }) {
            FormField("Exercise name", exName, { exName = it })
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FormField("Sets", setsText, { setsText = it.take(2) }, Modifier.weight(1f))
                FormField("Reps", repsText, { repsText = it.take(3) }, Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Bodyweight", Modifier.weight(1f))
                Switch(checked = isBodyweight, onCheckedChange = { isBodyweight = it })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!isBodyweight) {
                    FormField("Weight (kg)", weightText, { weightText = it.take(6) }, Modifier.weight(1f))
                }
                FormField("Rest (sec)", restText, { restText = it.take(4) }, Modifier.weight(1f))
            }
            val parsedSets = setsText.toIntOrNull()?.coerceIn(1, 20) ?: 0
            val parsedReps = repsText.toIntOrNull()?.coerceIn(1, 200) ?: 0
            val parsedWeight = if (isBodyweight) 0.0 else weightText.cleanNumber().coerceAtLeast(0.0)
            val parsedRest = restText.toIntOrNull()?.coerceIn(0, 600) ?: 90
            Button(
                onClick = {
                    val newEx = GymExercise(
                        name = exName.trim(),
                        rest = parsedRest,
                        bodyweight = isBodyweight,
                        sets = List(parsedSets) { GymSet(reps = parsedReps, weight = parsedWeight, done = false) }
                    )
                    publish(workingState.copy(exercises = workingState.exercises + newEx))
                    showAddExercise = false
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = exName.isNotBlank() && parsedSets > 0 && parsedReps > 0
            ) {
                Text("Add to workout")
            }
        }
    }
}

private suspend fun saveGymBitmap(store: LocalStore, bitmap: Bitmap): String = withContext(Dispatchers.IO) {
    val outputName = "gym_${UUID.randomUUID()}.jpg"
    store.withMediaLock {
        val file = store.photoFile(outputName) ?: error("Invalid workout photo")
        val temporary = File(store.photoDirectory, ".$outputName.${UUID.randomUUID()}.tmp")
        try {
            temporary.outputStream().use { output ->
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)) {
                    "Unable to encode workout photo"
                }
                output.fd.sync()
            }
            check(temporary.renameTo(file)) { "Unable to save workout photo" }
            outputName
        } finally {
            temporary.delete()
        }
    }
}

private fun decodeGymUri(context: android.content.Context, uri: Uri): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sampleSize = 1
    while (maxOf(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) > 1280) sampleSize *= 2
    val decoded = resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(
            it,
            null,
            BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        )
    } ?: return null
    val orientation = resolver.openInputStream(uri)?.use { stream ->
        runCatching {
            ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    } ?: ExifInterface.ORIENTATION_NORMAL
    return orientGymBitmap(decoded, orientation)
}

private fun decodeGymPhotoFile(file: File?, maxSide: Int): Bitmap? {
    if (file?.isFile != true) return null
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > maxSide || bounds.outHeight / sample > maxSide) sample *= 2
        val decoded = BitmapFactory.decodeFile(
            file.absolutePath,
            BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
        ) ?: return null
        val orientation = runCatching {
            ExifInterface(file.absolutePath).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        orientGymBitmap(decoded, orientation)
    }.getOrNull()
}

private fun orientGymBitmap(decoded: Bitmap, orientation: Int): Bitmap {
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(-1f, -1f)
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> {
            matrix.postRotate(90f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_TRANSPOSE -> {
            matrix.postRotate(270f)
            matrix.postScale(-1f, 1f)
        }
    }
    if (matrix.isIdentity) return decoded
    val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
    if (rotated !== decoded) decoded.recycle()
    return rotated
}

@Composable
private fun gymPhotoAsync(file: File?, maxSide: Int): Bitmap? {
    val image by produceState<Bitmap?>(null, file?.absolutePath, file?.lastModified(), maxSide) {
        value = withContext(Dispatchers.IO) { decodeGymPhotoFile(file, maxSide) }
    }
    return image
}

private fun parseExercises(template: JSONObject): List<GymExercise> {
    val array = template.optJSONArray("exercises") ?: return emptyList()
    return (0 until array.length()).mapNotNull { index ->
        val exercise = array.optJSONObject(index) ?: return@mapNotNull null
        val setsArray = exercise.optJSONArray("sets") ?: JSONArray()
        GymExercise(
            name = exercise.optString("name", "Exercise"),
            rest = exercise.optInt("rest", 90),
            bodyweight = exercise.optBoolean("bodyweight", false),
            sets = (0 until setsArray.length()).mapNotNull { setIndex ->
                val set = setsArray.optJSONObject(setIndex) ?: return@mapNotNull null
                GymSet(set.optInt("reps", 10), set.optDouble("weight", 0.0), false)
            }
        )
    }
}

private fun countSets(template: JSONObject): Int {
    val array = template.optJSONArray("exercises") ?: return 0
    var total = 0
    for (i in 0 until array.length()) {
        total += array.optJSONObject(i)?.optJSONArray("sets")?.length() ?: 0
    }
    return total
}

private fun workoutVolume(workout: JSONObject): Double {
    val array = workout.optJSONArray("exercises") ?: return 0.0
    var total = 0.0
    for (i in 0 until array.length()) {
        val sets = array.optJSONObject(i)?.optJSONArray("sets") ?: continue
        for (j in 0 until sets.length()) {
            val set = sets.optJSONObject(j) ?: continue
            if (set.optBoolean("done")) total += set.optInt("reps") * set.optDouble("weight")
        }
    }
    return total
}

private fun personalRecords(workouts: List<JSONObject>): List<Pair<String, Double>> {
    val best = mutableMapOf<String, Double>()
    workouts.forEach { workout ->
        val array = workout.optJSONArray("exercises") ?: return@forEach
        for (i in 0 until array.length()) {
            val exercise = array.optJSONObject(i) ?: continue
            val name = exercise.optString("name")
            val sets = exercise.optJSONArray("sets") ?: continue
            for (j in 0 until sets.length()) {
                val set = sets.optJSONObject(j) ?: continue
                if (!set.optBoolean("done")) continue
                val weight = set.optDouble("weight", 0.0)
                if (name.isNotBlank() && weight > (best[name] ?: 0.0)) best[name] = weight
            }
        }
    }
    return best.entries.sortedByDescending { it.value }.take(6).map { it.key to it.value }
}

private fun formatWorkoutDate(iso: String): String = try {
    LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH))
} catch (_: Exception) {
    iso
}

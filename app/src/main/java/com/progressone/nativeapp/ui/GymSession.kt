package com.progressone.nativeapp.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.progressone.nativeapp.data.GymWorkoutOcr
import com.progressone.nativeapp.data.LocalStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

@Composable
internal fun GymSession(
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
        title = { Text(tr("Discard this workout?")) },
        text = { Text(tr("Completed sets and the attached photo of this session will be lost. Use Finish workout to save it.")) },
        confirmButton = {
            TextButton(onClick = { confirmExit = false; discardAndExit() }) { Text(tr("Discard")) }
        },
        dismissButton = { TextButton(onClick = { confirmExit = false }) { Text(tr("Keep training")) } }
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
                    Icon(Icons.Rounded.Close, contentDescription = tr("Close session"))
                }
                Column(Modifier.weight(1f)) {
                    Text(tr(templateName), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "${elapsedSeconds / 60}:${"%02d".format(elapsedSeconds % 60)} ${tr("elapsed")} · $doneSets/$totalSets ${tr("sets")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Mist
                    )
                }
                IconButton(onClick = ::snapSessionPhoto) {
                    Icon(
                        Icons.Rounded.CameraAlt,
                        contentDescription = tr("Attach workout photo"),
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
                var sessionOcrHint by remember(workingState.photo) { mutableStateOf("") }
                if (sessionBmp != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Image(
                            sessionBmp.asImageBitmap(),
                            contentDescription = "Attached workout photo",
                            modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        AssistChip(
                            onClick = {
                                scope.launch {
                                    sessionOcrHint = tr("Reading display…")
                                    GymWorkoutOcr.extractFromBitmap(sessionBmp)
                                        .onSuccess { m ->
                                            sessionOcrHint = if (m.hasAny) m.summaryNote
                                            else tr("No duration, km or kcal found on photo.")
                                        }
                                        .onFailure { sessionOcrHint = tr("OCR unavailable right now.") }
                                }
                            },
                            label = { Text(tr("Read display (OCR)")) },
                            leadingIcon = { Icon(Icons.Rounded.DocumentScanner, null, Modifier.size(16.dp)) }
                        )
                        if (sessionOcrHint.isNotBlank()) {
                            Text(sessionOcrHint, style = MaterialTheme.typography.bodySmall, color = Mint)
                        }
                    }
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
                            Text("${tr("Rest")} · ${restRemaining}s", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(tr("Breathe, then start the next set."), style = MaterialTheme.typography.bodySmall, color = Mist)
                        }
                        TextButton(onClick = { publish(workingState.copy(restRemaining = 0)) }) { Text(tr("Skip")) }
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
                                "${tr("rest")} ${exercise.rest}s",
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
                                "${tr("Set")} ${setIndex + 1}",
                                Modifier.width(54.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = Mist
                            )
                            Text(
                                "${set.reps} ${tr("reps")}",
                                Modifier.width(66.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (exercise.bodyweight) {
                                Text(tr("bodyweight"), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = Mist)
                            } else {
                                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { adjust(exIndex, setIndex, -2.5) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = tr("Decrease weight"), modifier = Modifier.size(16.dp))
                                    }
                                    Text(
                                        "%.1f kg".format(AppLocalization.locale, set.weight),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    IconButton(
                                        onClick = { adjust(exIndex, setIndex, 2.5) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = tr("Increase weight"), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            IconButton(onClick = { toggle(exIndex, setIndex) }) {
                                Icon(
                                    imageVector = if (set.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (set.done) tr("Set done") else tr("Mark set done"),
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
                        Text(tr("Add set"))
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
                Text(tr("Add exercise"))
            }
        }

        item {
            Button(
                onClick = {
                    val durationMin = (elapsedSeconds / 60).coerceAtLeast(1)
                    val startTimeStr = LocalTime.now().minusMinutes(durationMin.toLong())
                        .format(DateTimeFormatter.ofPattern("HH:mm", Locale.US))
                    val record = LocalStore.obj(
                        "name" to templateName,
                        "date" to LocalDate.now().toString(),
                        "startTime" to startTimeStr,
                        "duration" to durationMin,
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
                Text(tr("Finish workout"))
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
                Text(tr("Bodyweight"), Modifier.weight(1f))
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
                Text(tr("Add to workout"))
            }
        }
    }
}

package com.progressone.nativeapp.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.progressone.nativeapp.ai.AiClient
import com.progressone.nativeapp.ai.AiSettings
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.WorkoutPlan
import com.progressone.nativeapp.data.WorkoutPlanValidator
import com.progressone.nativeapp.media.ImageProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

private val PHYSIQUE_ANGLES = listOf("front" to "Front", "side" to "Side", "back" to "Rear")

private const val VISION_SYSTEM_PROMPT =
    "You are a training program architect. Generate a structured weekly workout split JSON ONLY. " +
        "Do NOT estimate body fat percentage, weight, health metrics, or comment on body appearance. " +
        "Return strict JSON matching: {\"name\":\"string\",\"goal\":\"string\",\"notes\":\"string\"," +
        "\"days\":[{\"title\":\"string\",\"focus\":\"string\",\"exercises\":[{\"name\":\"string\"," +
        "\"sets\":3,\"reps\":\"8-12\",\"restSec\":90}]}]}."

@Composable
internal fun GymPhysiqueSection(
    store: LocalStore,
    snapshot: AppSnapshot,
    discipline: String,
    onOpenSettings: () -> Unit,
    onPlanDraftReady: (WorkoutPlan) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val todayIso = LocalDate.now().toString()
    val consentAccepted = remember(store.revision) {
        store.setting("physique_consent_accepted", "false") == "true"
    }
    val aiSettings = remember(store.revision) { AiSettings.load(store) }
    val aiHost = remember(aiSettings.endpoint) {
        AiClient.validateEndpoint(aiSettings.endpoint).getOrNull()?.host.orEmpty()
    }

    var selectedAngle by rememberSaveable { mutableStateOf("front") }
    var pendingCaptureFile by rememberSaveable { mutableStateOf("") }
    var pendingCaptureAngle by rememberSaveable { mutableStateOf("front") }
    var statusMessage by rememberSaveable { mutableStateOf("") }
    var busyAi by remember { mutableStateOf(false) }
    var confirmAiPhoto by remember { mutableStateOf<JSONObject?>(null) }
    var beforeId by rememberSaveable { mutableStateOf("") }
    var afterId by rememberSaveable { mutableStateOf("") }

    val anglePhotos = remember(snapshot.physiquePhotos, selectedAngle) {
        snapshot.physiquePhotos
            .filter { it.optString("angle") == selectedAngle }
            .sortedBy { it.optString("date") }
    }

    LaunchedEffect(anglePhotos) {
        if (anglePhotos.size >= 2) {
            if (anglePhotos.none { it.optString("id") == beforeId }) {
                beforeId = anglePhotos.first().optString("id")
            }
            if (anglePhotos.none { it.optString("id") == afterId }) {
                afterId = anglePhotos.last().optString("id")
            }
        } else {
            beforeId = ""
            afterId = ""
        }
    }

    fun persistPhysiqueRecord(filename: String, angle: String) {
        val record = LocalStore.obj(
            "angle" to angle,
            "date" to todayIso,
            "photo" to filename,
        )
        if (!store.put("physique_photo", record)) {
            store.cleanupUnreferencedPhoto(filename)
            statusMessage = tr("Could not save photo.")
        } else {
            statusMessage = ""
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val captured = pendingCaptureFile
        val angle = pendingCaptureAngle
        pendingCaptureFile = ""
        val file = store.photoFile(captured)
        if (ok && captured.isNotBlank() && file != null && file.isFile && file.length() > 0L) {
            persistPhysiqueRecord(captured, angle)
        } else {
            if (captured.isNotBlank()) store.cleanupUnreferencedPhoto(captured)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val angle = selectedAngle
            scope.launch {
                var bmp: Bitmap? = null
                try {
                    bmp = ImageProcessor.decode(context, uri)
                    val saved = ImageProcessor.saveJpeg(store, bmp, prefix = "physique", quality = 86)
                    persistPhysiqueRecord(saved, angle)
                } catch (e: Exception) {
                    statusMessage = e.localizedMessage ?: tr("Could not import photo.")
                } finally {
                    bmp?.recycle()
                }
            }
        }
    }

    fun launchCamera(angle: String) {
        runCatching {
            val name = "physique_${UUID.randomUUID()}.jpg"
            val file = store.photoFile(name) ?: error("Cannot create photo file")
            file.parentFile?.mkdirs()
            if (!file.exists()) file.createNewFile()
            pendingCaptureFile = name
            pendingCaptureAngle = angle
            cameraLauncher.launch(FileProvider.getUriForFile(context, "${context.packageName}.files", file))
        }.onFailure {
            pendingCaptureFile = ""
            statusMessage = it.localizedMessage ?: tr("Camera unavailable.")
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(SpaceMd)) {
        // Non-medical disclaimer banner
        FrostCard(Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(SpaceSm)
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = Mist, modifier = Modifier.size(18.dp))
                Text(
                    tr("For personal visual tracking and training structure only — not medical advice or body-fat estimation."),
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist,
                )
            }
        }

        if (!consentAccepted) {
            FrostCard(Modifier.fillMaxWidth(), highlighted = true) {
                Eyebrow("PROGRESS PHOTOS", Ice)
                Text(tr("Privacy consent required"), style = MaterialTheme.typography.titleMedium)
                Text(
                    tr("Physique photos stay in private app storage, are excluded from backups by default, and are never sent to any AI endpoint without per-action confirmation."),
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist,
                )
                Button(
                    onClick = { store.setSetting("physique_consent_accepted", "true") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(SpaceSm))
                    Text(tr("I understand and enable"))
                }
            }
        } else {
            // Angle selector & capture card
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("PROGRESS PHOTOS", Mint)
                Row(horizontalArrangement = Arrangement.spacedBy(SpaceSm), modifier = Modifier.fillMaxWidth()) {
                    PHYSIQUE_ANGLES.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedAngle == key,
                            onClick = { selectedAngle = key },
                            label = { Text(tr(label)) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(SpaceSm), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { launchCamera(selectedAngle) },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(SpaceXs))
                        Text(tr("Add photo"))
                    }
                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(SpaceXs))
                        Text(tr("Gallery"))
                    }
                }
                if (statusMessage.isNotBlank()) {
                    Text(statusMessage, style = MaterialTheme.typography.bodySmall, color = Danger)
                }
            }

            // Before / After Comparison
            if (anglePhotos.size >= 2) {
                val beforeRecord = anglePhotos.firstOrNull { it.optString("id") == beforeId } ?: anglePhotos.first()
                val afterRecord = anglePhotos.firstOrNull { it.optString("id") == afterId } ?: anglePhotos.last()
                val beforeBmp = gymPhotoAsync(store.photoFile(beforeRecord.optString("photo")), 520)
                val afterBmp = gymPhotoAsync(store.photoFile(afterRecord.optString("photo")), 520)

                FrostCard(Modifier.fillMaxWidth()) {
                    SectionHeading(tr("Before / After"), tr("Select two dates to compare"))
                    Row(horizontalArrangement = Arrangement.spacedBy(SpaceSm), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(tr("Before"), style = MaterialTheme.typography.labelSmall, color = Mist)
                            if (beforeBmp != null) {
                                Image(
                                    beforeBmp.asImageBitmap(),
                                    contentDescription = tr("Before"),
                                    modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(RadiusMd)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    Modifier.fillMaxWidth().height(170.dp).background(GlassLight, RoundedCornerShape(RadiusMd)),
                                    contentAlignment = Alignment.Center
                                ) { Icon(Icons.Rounded.Image, contentDescription = null, tint = Mist) }
                            }
                            Text(formatWorkoutDate(beforeRecord.optString("date")), style = MaterialTheme.typography.labelSmall, color = Mist)
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(tr("After"), style = MaterialTheme.typography.labelSmall, color = Mint)
                            if (afterBmp != null) {
                                Image(
                                    afterBmp.asImageBitmap(),
                                    contentDescription = tr("After"),
                                    modifier = Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(RadiusMd)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    Modifier.fillMaxWidth().height(170.dp).background(GlassLight, RoundedCornerShape(RadiusMd)),
                                    contentAlignment = Alignment.Center
                                ) { Icon(Icons.Rounded.Image, contentDescription = null, tint = Mist) }
                            }
                            Text(formatWorkoutDate(afterRecord.optString("date")), style = MaterialTheme.typography.labelSmall, color = Mint)
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(SpaceXs)) {
                        items(anglePhotos, key = { "cmp_${it.optString("id")}" }) { rec ->
                            val id = rec.optString("id")
                            val isBefore = id == beforeRecord.optString("id")
                            val isAfter = id == afterRecord.optString("id")
                            FilterChip(
                                selected = isBefore || isAfter,
                                onClick = {
                                    if (!isBefore && !isAfter) {
                                        beforeId = afterRecord.optString("id")
                                        afterId = id
                                    }
                                },
                                label = {
                                    val tag = when {
                                        isBefore -> " (1)"
                                        isAfter -> " (2)"
                                        else -> ""
                                    }
                                    Text("${rec.optString("date")}$tag")
                                }
                            )
                        }
                    }
                }
            }

            // Timeline list for selected angle
            if (anglePhotos.isEmpty()) {
                EmptyPanel(
                    title = "No physique photos yet",
                    subtitle = "Take or import a front, side, or back photo to start your private timeline.",
                ) { launchCamera(selectedAngle) }
            } else {
                anglePhotos.sortedByDescending { it.optString("date") }.forEach { rec ->
                    val bmp = gymPhotoAsync(store.photoFile(rec.optString("photo")), 360)
                    FrostCard(Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SpaceMd)
                        ) {
                            if (bmp != null) {
                                Image(
                                    bmp.asImageBitmap(),
                                    contentDescription = tr(PHYSIQUE_ANGLES.firstOrNull { it.first == selectedAngle }?.second ?: "Front"),
                                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(RadiusMd)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    Modifier.size(72.dp).background(GlassLight, RoundedCornerShape(RadiusMd)),
                                    contentAlignment = Alignment.Center
                                ) { Icon(Icons.Rounded.Image, contentDescription = null, tint = Mist) }
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    formatWorkoutDate(rec.optString("date")),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    tr(PHYSIQUE_ANGLES.firstOrNull { it.first == selectedAngle }?.second ?: "Front"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Mist
                                )
                            }
                            IconButton(
                                onClick = { store.remove("physique_photo", rec.optString("id")) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = tr("Delete photo"), tint = Mist)
                            }
                        }
                    }
                }
            }

            // Workout Plan Generator (AI with explicit per-action consent OR honest offline template)
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("WORKOUT PLAN GENERATOR", Ice)
                if (aiSettings.isConfigured && aiHost.isNotBlank()) {
                    Text(
                        tr("Generate an editable weekly split from a selected photo using your configured OpenAI-compatible vision endpoint."),
                        style = MaterialTheme.typography.bodySmall,
                        color = Mist,
                    )
                    Button(
                        onClick = {
                            val target = anglePhotos.lastOrNull() ?: snapshot.physiquePhotos.lastOrNull()
                            if (target == null) {
                                statusMessage = tr("Add a physique photo first.")
                            } else {
                                confirmAiPhoto = target
                            }
                        },
                        enabled = !busyAi && snapshot.physiquePhotos.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(SpaceSm))
                        Text(if (busyAi) tr("Generating plan…") else tr("Generate plan from photo (AI)"))
                    }
                } else {
                    Text(
                        tr("AI is not configured. Configure an OpenAI-compatible vision endpoint in Settings, or build an honest offline template from your profile."),
                        style = MaterialTheme.typography.bodySmall,
                        color = Mist,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(SpaceSm), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val weight = store.setting("user_weight_kg", "").toDoubleOrNull()
                                val height = store.setting("user_height_cm", "").toDoubleOrNull()
                                onPlanDraftReady(
                                    WorkoutPlanValidator.buildOfflineTemplatePlan(
                                        discipline = discipline,
                                        weightKg = weight,
                                        heightCm = height,
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text(tr("Create offline template plan"))
                        }
                        OutlinedButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(tr("Open Settings"))
                        }
                    }
                }
            }
        }
    }

    confirmAiPhoto?.let { photoRec ->
        val hostLabel = aiHost.ifBlank { aiSettings.endpoint }
        AppDialog(
            title = trf("Send photo to %s?", hostLabel),
            message = trf(
                "Only the selected photo and a structured prompt will be sent once to %s to draft an editable workout plan. No body-fat estimate is requested.",
                hostLabel,
            ),
            confirmLabel = tr("Send once"),
            dismissLabel = tr("Cancel"),
            onConfirm = {
                confirmAiPhoto = null
                scope.launch {
                    busyAi = true
                    statusMessage = ""
                    try {
                        val file = store.photoFile(photoRec.optString("photo"))
                            ?: error("Photo file missing.")
                        val bmp = withContext(Dispatchers.IO) { decodeGymFile(file, 960) }
                            ?: error("Could not decode photo.")
                        val b64 = try {
                            ImageProcessor.encodeBase64Jpeg(bmp, maxSide = 768, quality = 80)
                        } finally {
                            bmp.recycle()
                        }
                        val weight = store.setting("user_weight_kg", "")
                        val height = store.setting("user_height_cm", "")
                        val userPrompt = buildString {
                            append("Build a balanced $discipline weekly workout plan as strict JSON only.")
                            if (weight.isNotBlank() && height.isNotBlank()) {
                                append(" Profile: ${weight}kg, ${height}cm.")
                            }
                            append(" Focus strictly on structure, exercises, sets, reps, and rest seconds.")
                        }
                        val raw = AiClient.sendVisionJsonRequest(
                            settings = aiSettings,
                            systemPrompt = VISION_SYSTEM_PROMPT,
                            userPrompt = userPrompt,
                            base64Jpeg = b64,
                        ).getOrThrow()
                        val parsed = WorkoutPlanValidator.parseAndValidateJson(raw, source = "ai").getOrThrow()
                        onPlanDraftReady(parsed)
                    } catch (e: Exception) {
                        statusMessage = e.localizedMessage ?: tr("Could not generate workout plan.")
                    } finally {
                        busyAi = false
                    }
                }
            },
            onDismiss = { confirmAiPhoto = null },
        )
    }
}

private fun decodeGymFile(file: java.io.File, maxSide: Int): Bitmap? = runCatching {
    val opts = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
    android.graphics.BitmapFactory.decodeFile(file.absolutePath, opts)
    var sample = 1
    while (maxOf(opts.outWidth / sample, opts.outHeight / sample) > maxSide) sample *= 2
    android.graphics.BitmapFactory.decodeFile(
        file.absolutePath,
        android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
    )
}.getOrNull()

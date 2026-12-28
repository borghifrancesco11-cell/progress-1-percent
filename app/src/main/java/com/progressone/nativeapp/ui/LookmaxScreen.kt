package com.progressone.nativeapp.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.progressone.nativeapp.data.LocalCoachEngine
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.LookmaxDefaults
import com.progressone.nativeapp.data.LookmaxEngine
import com.progressone.nativeapp.data.enabledModuleIds
import com.progressone.nativeapp.media.ImageProcessor
import com.progressone.nativeapp.ui.lookmax.LookmaxSynergyStrip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

private val LOOKMAX_PERIODS = listOf("am" to "AM", "pm" to "PM", "weekly" to "Weekly")
private val LOOKMAX_CATEGORIES = listOf(
    "skincare" to "Skincare",
    "grooming" to "Grooming",
    "posture" to "Posture",
    "hydration" to "Hydration",
    "hygiene" to "Hygiene",
    "style" to "Style",
)
private val LOOKMAX_ANGLES = listOf("front" to "Front", "side" to "Side", "posture" to "Posture")

private fun lookmaxCategoryLabel(key: String): String =
    LOOKMAX_CATEGORIES.firstOrNull { it.first == key }?.second ?: key.replaceFirstChar { it.uppercase() }

/** Grounded, non-medical personal care & grooming screen (Care & Look / `lookmax`). */
@Composable
fun LookmaxScreen(
    store: LocalStore,
    snapshot: AppSnapshot,
    onOpen: (String) -> Unit,
) {
    LaunchedEffect(Unit) {
        LookmaxDefaults.seedIfEmpty(store)
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val todayIso = LocalDate.now().toString()
    val enabledIds = remember(store.revision) { store.enabledModuleIds() }
    val sleepTarget = remember(store.revision) {
        (store.setting("sleep_target_hours", "8").toDoubleOrNull() ?: 8.0).coerceIn(4.0, 12.0)
    }

    val summary = remember(snapshot.lookmaxItems, snapshot.logs, todayIso) {
        LookmaxEngine.summary(snapshot, todayIso)
    }
    val coachInsight = remember(snapshot, enabledIds, sleepTarget, todayIso) {
        LocalCoachEngine.lookmax(snapshot, enabledIds, sleepTarget, todayIso)
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var editingItem by remember { mutableStateOf<JSONObject?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    var deletingItem by remember { mutableStateOf<JSONObject?>(null) }

    val activeItems = remember(snapshot.lookmaxItems) {
        snapshot.lookmaxItems
            .filter { it.optBoolean("active", true) }
            .sortedBy { it.optInt("sortOrder", 0) }
    }
    val amItems = remember(activeItems) { activeItems.filter { it.optString("period") == "am" } }
    val pmItems = remember(activeItems) { activeItems.filter { it.optString("period") == "pm" } }
    val weeklyItems = remember(activeItems) { activeItems.filter { it.optString("period") == "weekly" } }

    val tabs = listOf(tr("Routine"), tr("Consistency"), tr("Check-in"))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = SpaceMd),
        verticalArrangement = Arrangement.spacedBy(SpaceMd)
    ) {
        item {
            PageHeading(
                "LOOK & CARE · DAILY ROUTINE",
                "Care & Look",
                "Daily grooming, skincare, posture & style routine"
            )
        }

        // Compact Hero Summary
        item {
            val pct = summary.score ?: 0
            FrostCard(Modifier.fillMaxWidth(), highlighted = true) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SpaceMd)
                ) {
                    ProgressRing(
                        progress = if (summary.dailyTotal > 0) summary.dailyDone.toFloat() / summary.dailyTotal else 0f,
                        modifier = Modifier.size(84.dp),
                        caption = if (summary.score != null) "$pct%" else "care",
                        sizeDp = 84.dp
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Eyebrow("TODAY", Mint)
                        Text(
                            text = "${summary.dailyDone}/${summary.dailyTotal} ${tr("daily steps")}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(SpaceSm)) {
                            Text(
                                "AM ${summary.amDone}/${summary.amTotal}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (summary.amTotal > 0 && summary.amDone == summary.amTotal) Mint else Mist
                            )
                            Text(
                                "PM ${summary.pmDone}/${summary.pmTotal}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (summary.pmTotal > 0 && summary.pmDone == summary.pmTotal) Mint else Mist
                            )
                            Text(
                                "${tr("Wk")} ${summary.weeklyDone}/${summary.weeklyTotal}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Mist
                            )
                            Text(
                                "${summary.streak}${tr("d")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Ice
                            )
                        }
                    }
                }
            }
        }

        // 3-Tab Switcher matching GymOverview style
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GlassLight, RoundedCornerShape(RadiusMd))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEachIndexed { index, label ->
                    val selected = selectedTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .background(
                                if (selected) Ice.copy(alpha = 0.22f) else Color.Transparent,
                                RoundedCornerShape(RadiusSm)
                            )
                            .clickable { selectedTab = index }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Ice else Mist,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    LookmaxSynergyStrip(
                        snapshot = snapshot,
                        enabledModules = enabledIds,
                        todayIso = todayIso,
                        onOpen = onOpen
                    )
                }

                if (amItems.isNotEmpty()) {
                    item { Eyebrow("MORNING · AM", Ice) }
                    items(amItems, key = { "lm_${it.optString("id")}" }) { item ->
                        LookmaxStepRow(
                            item = item,
                            logs = snapshot.logs,
                            todayIso = todayIso,
                            onToggle = { done ->
                                if (done) store.deleteEntry(item.optString("id"), todayIso)
                                else store.saveEntry(item.optString("id"), todayIso, 1.0, "done")
                            },
                            onEdit = { editingItem = item; showEditor = true }
                        )
                    }
                }

                if (pmItems.isNotEmpty()) {
                    item { Eyebrow("EVENING · PM", Lavender) }
                    items(pmItems, key = { "lm_${it.optString("id")}" }) { item ->
                        LookmaxStepRow(
                            item = item,
                            logs = snapshot.logs,
                            todayIso = todayIso,
                            onToggle = { done ->
                                if (done) store.deleteEntry(item.optString("id"), todayIso)
                                else store.saveEntry(item.optString("id"), todayIso, 1.0, "done")
                            },
                            onEdit = { editingItem = item; showEditor = true }
                        )
                    }
                }

                if (weeklyItems.isNotEmpty()) {
                    item { Eyebrow("WEEKLY", Mint) }
                    items(weeklyItems, key = { "lm_${it.optString("id")}" }) { item ->
                        LookmaxStepRow(
                            item = item,
                            logs = snapshot.logs,
                            todayIso = todayIso,
                            onToggle = { done ->
                                val doneDate = LookmaxEngine.weeklyDoneDate(item, snapshot.logs, todayIso)
                                if (done && doneDate != null) store.deleteEntry(item.optString("id"), doneDate)
                                else store.saveEntry(item.optString("id"), todayIso, 1.0, "done")
                            },
                            onEdit = { editingItem = item; showEditor = true }
                        )
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(SpaceSm), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(
                            onClick = { editingItem = null; showEditor = true },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(SpaceXs))
                            Text(tr("Add step"))
                        }
                        OutlinedButton(
                            onClick = { confirmReset = true },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(tr("Reset defaults"))
                        }
                    }
                }
            }

            1 -> {
                item {
                    CoachCard(
                        insight = coachInsight,
                        onAction = { route ->
                            if (route == "lookmax") selectedTab = 0 else onOpen(route)
                        }
                    )
                }

                item {
                    val bars = remember(snapshot.lookmaxItems, snapshot.logs, todayIso) {
                        LookmaxEngine.lastSevenDays(snapshot, LocalDate.parse(todayIso))
                    }
                    val fmt = DateTimeFormatter.ofPattern("EEEEE", AppLocalization.locale)
                    FrostCard(Modifier.fillMaxWidth()) {
                        SectionHeading(tr("Last 7 days"), tr("AM + PM routine completion"))
                        Spacer(Modifier.height(SpaceSm))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            bars.forEach { day ->
                                val dayLabel = runCatching { LocalDate.parse(day.date).format(fmt) }.getOrDefault("·")
                                Column(
                                    modifier = Modifier.width(36.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        if (day.pct > 0) "${day.pct}%" else "-",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (day.isToday) Ice else Mist,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Box(Modifier.height(72.dp), contentAlignment = Alignment.BottomCenter) {
                                        Box(
                                            Modifier
                                                .width(16.dp)
                                                .fillMaxHeight((day.pct / 100f).coerceAtLeast(0.06f))
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    when {
                                                        day.pct <= 0 -> GlassLight
                                                        day.isToday -> Ice
                                                        day.pct >= 80 -> Mint.copy(alpha = 0.7f)
                                                        else -> Ice.copy(alpha = 0.35f)
                                                    }
                                                )
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        dayLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (day.isToday) Ice else Mist
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    val adherence = remember(snapshot.lookmaxItems, snapshot.logs, todayIso) {
                        LookmaxEngine.categoryAdherence7d(snapshot, LocalDate.parse(todayIso))
                    }
                    if (adherence.isNotEmpty()) {
                        FrostCard(Modifier.fillMaxWidth()) {
                            SectionHeading(tr("Category consistency"), tr("Rolling 7-day adherence"))
                            Column(verticalArrangement = Arrangement.spacedBy(SpaceSm)) {
                                adherence.forEach { (cat, ratio) ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(tr(lookmaxCategoryLabel(cat)), style = MaterialTheme.typography.bodySmall)
                                            Text("${(ratio * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Mist)
                                        }
                                        LinearProgressIndicator(
                                            progress = { ratio },
                                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(RadiusSm)),
                                            color = if (ratio >= 0.75f) Mint else Ice,
                                            trackColor = GlassLight
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    FrostCard(Modifier.fillMaxWidth()) {
                        Eyebrow("FOUNDATIONS", Mist)
                        Column(verticalArrangement = Arrangement.spacedBy(SpaceXs)) {
                            Text(tr("• Gentle cleansing beats harsh scrubs for daily consistency."), style = MaterialTheme.typography.bodySmall, color = Mist)
                            Text(tr("• Broad-spectrum SPF is the single highest-impact daily habit."), style = MaterialTheme.typography.bodySmall, color = Mist)
                            Text(tr("• Posture breaks reduce neck and shoulder fatigue from screens."), style = MaterialTheme.typography.bodySmall, color = Mist)
                            Text(tr("• Sleep, nutrition and movement show up visibly over weeks."), style = MaterialTheme.typography.bodySmall, color = Mist)
                        }
                    }
                }
            }

            else -> {
                item {
                    LookmaxCheckInSection(
                        store = store,
                        snapshot = snapshot,
                        todayIso = todayIso,
                        context = context,
                        scope = scope,
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showEditor) {
        LookmaxItemEditor(
            store = store,
            original = editingItem,
            nextSortOrder = (snapshot.lookmaxItems.maxOfOrNull { it.optInt("sortOrder", 0) } ?: 0) + 1,
            onRequestDelete = { item ->
                showEditor = false
                deletingItem = item
            },
            onDismiss = { showEditor = false }
        )
    }

    if (confirmReset) {
        AppDialog(
            title = tr("Reset defaults"),
            message = tr("Missing default steps will be restored. Custom steps and completion history are kept."),
            confirmLabel = tr("Restore"),
            dismissLabel = tr("Cancel"),
            onConfirm = {
                LookmaxDefaults.resetDefaults(store)
                confirmReset = false
            },
            onDismiss = { confirmReset = false }
        )
    }

    deletingItem?.let { item ->
        AppDialog(
            title = tr("Delete step"),
            message = trf("Remove '%s' and its completion log?", item.optString("title")),
            confirmLabel = tr("Delete"),
            dismissLabel = tr("Cancel"),
            destructive = true,
            onConfirm = {
                store.remove("lookmax_item", item.optString("id"))
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }
}

@Composable
private fun LookmaxStepRow(
    item: JSONObject,
    logs: List<LocalStore.Entry>,
    todayIso: String,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
) {
    val isWeekly = item.optString("period") == "weekly"
    val done = LookmaxEngine.isItemDoneOn(item, logs, todayIso)
    val streak = if (!isWeekly) {
        LookmaxEngine.itemStreak(item.optString("id"), logs, LocalDate.parse(todayIso))
    } else 0
    val weeklyDate = if (isWeekly && done) {
        LookmaxEngine.weeklyDoneDate(item, logs, todayIso)
    } else null

    FrostCard(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SpaceSm)
        ) {
            IconButton(
                onClick = { onToggle(done) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (done) tr("Mark incomplete") else tr("Mark done"),
                    tint = if (done) Mint else Mist,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tr(item.optString("title")),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (done) Mist else MaterialTheme.colorScheme.onBackground,
                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val metaParts = buildList {
                    add(tr(lookmaxCategoryLabel(item.optString("category"))))
                    if (weeklyDate != null) add("${tr("Done")} $weeklyDate")
                    else if (streak >= 2) add("${streak}${tr("d")}")
                    val note = item.optString("note").trim()
                    if (note.isNotBlank()) add(tr(note))
                }
                Text(
                    metaParts.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.Edit, contentDescription = tr("Edit step"), tint = Mist, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun LookmaxItemEditor(
    store: LocalStore,
    original: JSONObject?,
    nextSortOrder: Int,
    onRequestDelete: (JSONObject) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by remember(original) { mutableStateOf(original?.optString("title").orEmpty()) }
    var period by remember(original) { mutableStateOf(original?.optString("period")?.ifBlank { "am" } ?: "am") }
    var category by remember(original) { mutableStateOf(original?.optString("category")?.ifBlank { "skincare" } ?: "skincare") }
    var note by remember(original) { mutableStateOf(original?.optString("note").orEmpty()) }

    BottomSheetFrame(if (original == null) "Add step" else "Edit step", onDismiss) {
        FormField("Step title", title, { title = it.take(80) })
        Text(tr("Schedule"), style = MaterialTheme.typography.labelMedium, color = Mist)
        Row(horizontalArrangement = Arrangement.spacedBy(SpaceSm), modifier = Modifier.fillMaxWidth()) {
            LOOKMAX_PERIODS.forEach { (key, label) ->
                FilterChip(
                    selected = period == key,
                    onClick = { period = key },
                    label = { Text(tr(label)) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                )
            }
        }
        Text(tr("Category"), style = MaterialTheme.typography.labelMedium, color = Mist)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(SpaceXs)) {
            items(LOOKMAX_CATEGORIES) { (key, label) ->
                FilterChip(
                    selected = category == key,
                    onClick = { category = key },
                    label = { Text(tr(label)) }
                )
            }
        }
        FormField("Note (optional)", note, { note = it.take(160) })
        Button(
            onClick = {
                val obj = (original?.let { JSONObject(it.toString()) } ?: LocalStore.obj()).apply {
                    put("title", title.trim())
                    put("period", period)
                    put("category", category)
                    put("note", note.trim())
                    put("active", true)
                    if (!has("sortOrder")) put("sortOrder", nextSortOrder)
                    if (!has("created")) put("created", LocalDate.now().toString())
                }
                if (store.put("lookmax_item", obj)) onDismiss()
            },
            enabled = title.isNotBlank(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Text(tr(if (original == null) "Save step" else "Update step"))
        }
        if (original != null) {
            OutlinedButton(
                onClick = { onRequestDelete(original) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text(tr("Delete step"), color = Danger)
            }
        }
    }
}

@Composable
private fun LookmaxCheckInSection(
    store: LocalStore,
    snapshot: AppSnapshot,
    todayIso: String,
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
) {
    val consentAccepted = remember(store.revision) {
        store.setting("lookmax_consent_accepted", "false") == "true"
    }
    var selectedAngle by rememberSaveable { mutableStateOf("front") }
    var pendingCaptureFile by rememberSaveable { mutableStateOf("") }
    var pendingCaptureAngle by rememberSaveable { mutableStateOf("front") }
    var statusMessage by rememberSaveable { mutableStateOf("") }
    var beforeId by rememberSaveable { mutableStateOf("") }
    var afterId by rememberSaveable { mutableStateOf("") }

    val anglePhotos = remember(snapshot.lookmaxPhotos, selectedAngle) {
        snapshot.lookmaxPhotos
            .filter { it.optString("angle") == selectedAngle }
            .sortedBy { it.optString("date") }
    }

    LaunchedEffect(anglePhotos) {
        if (anglePhotos.size >= 2) {
            if (anglePhotos.none { it.optString("id") == beforeId }) beforeId = anglePhotos.first().optString("id")
            if (anglePhotos.none { it.optString("id") == afterId }) afterId = anglePhotos.last().optString("id")
        } else {
            beforeId = ""
            afterId = ""
        }
    }

    fun persistPhoto(filename: String, angle: String) {
        val rec = LocalStore.obj("angle" to angle, "date" to todayIso, "photo" to filename)
        if (!store.put("lookmax_photo", rec)) {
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
            persistPhoto(captured, angle)
        } else if (captured.isNotBlank()) {
            store.cleanupUnreferencedPhoto(captured)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val angle = selectedAngle
            scope.launch {
                var bmp: Bitmap? = null
                try {
                    bmp = ImageProcessor.decode(context, uri)
                    val saved = ImageProcessor.saveJpeg(store, bmp, prefix = "lookmax", quality = 86)
                    persistPhoto(saved, angle)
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
            val name = "lookmax_${UUID.randomUUID()}.jpg"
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
        FrostCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(SpaceSm)) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = Mist, modifier = Modifier.size(18.dp))
                Text(
                    tr("For personal grooming consistency and visual check-ins only — not medical, dermatological, or cosmetic advice."),
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist,
                )
            }
        }

        if (!consentAccepted) {
            FrostCard(Modifier.fillMaxWidth(), highlighted = true) {
                Eyebrow("PRIVATE CHECK-INS", Ice)
                Text(tr("Privacy consent required"), style = MaterialTheme.typography.titleMedium)
                Text(
                    tr("Care photos stay in private app storage, are excluded from backups by default, and are never scored, rated, or sent to any AI endpoint."),
                    style = MaterialTheme.typography.bodySmall,
                    color = Mist,
                )
                Button(
                    onClick = { store.setSetting("lookmax_consent_accepted", "true") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(SpaceSm))
                    Text(tr("I understand and enable"))
                }
            }
        } else {
            FrostCard(Modifier.fillMaxWidth()) {
                Eyebrow("PRIVATE CHECK-INS", Mint)
                Row(horizontalArrangement = Arrangement.spacedBy(SpaceSm), modifier = Modifier.fillMaxWidth()) {
                    LOOKMAX_ANGLES.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedAngle == key,
                            onClick = { selectedAngle = key },
                            label = { Text(tr(label)) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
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

            if (anglePhotos.size >= 2) {
                val beforeRec = anglePhotos.firstOrNull { it.optString("id") == beforeId } ?: anglePhotos.first()
                val afterRec = anglePhotos.firstOrNull { it.optString("id") == afterId } ?: anglePhotos.last()
                val beforeBmp = loadLookmaxBitmap(store.photoFile(beforeRec.optString("photo")), 500)
                val afterBmp = loadLookmaxBitmap(store.photoFile(afterRec.optString("photo")), 500)

                FrostCard(Modifier.fillMaxWidth()) {
                    SectionHeading(tr("Before / After"), tr("Select two dates to compare"))
                    Row(horizontalArrangement = Arrangement.spacedBy(SpaceSm), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(tr("Before"), style = MaterialTheme.typography.labelSmall, color = Mist)
                            if (beforeBmp != null) {
                                Image(
                                    beforeBmp.asImageBitmap(),
                                    contentDescription = tr("Before"),
                                    modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(RadiusMd)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(Modifier.fillMaxWidth().height(160.dp).background(GlassLight, RoundedCornerShape(RadiusMd)))
                            }
                            Text(beforeRec.optString("date"), style = MaterialTheme.typography.labelSmall, color = Mist)
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(tr("After"), style = MaterialTheme.typography.labelSmall, color = Mint)
                            if (afterBmp != null) {
                                Image(
                                    afterBmp.asImageBitmap(),
                                    contentDescription = tr("After"),
                                    modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(RadiusMd)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(Modifier.fillMaxWidth().height(160.dp).background(GlassLight, RoundedCornerShape(RadiusMd)))
                            }
                            Text(afterRec.optString("date"), style = MaterialTheme.typography.labelSmall, color = Mint)
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(SpaceXs)) {
                        items(anglePhotos, key = { "lmcmp_${it.optString("id")}" }) { rec ->
                            val id = rec.optString("id")
                            val sel = id == beforeRec.optString("id") || id == afterRec.optString("id")
                            FilterChip(
                                selected = sel,
                                onClick = {
                                    if (!sel) {
                                        beforeId = afterRec.optString("id")
                                        afterId = id
                                    }
                                },
                                label = { Text(rec.optString("date")) }
                            )
                        }
                    }
                }
            }

            if (anglePhotos.isEmpty()) {
                EmptyPanel(
                    title = "No check-in photos yet",
                    subtitle = "Save an optional private photo to compare routines over time."
                ) { launchCamera(selectedAngle) }
            } else {
                anglePhotos.sortedByDescending { it.optString("date") }.forEach { rec ->
                    val bmp = loadLookmaxBitmap(store.photoFile(rec.optString("photo")), 360)
                    FrostCard(Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(SpaceMd)
                        ) {
                            if (bmp != null) {
                                Image(
                                    bmp.asImageBitmap(),
                                    contentDescription = tr(LOOKMAX_ANGLES.firstOrNull { it.first == selectedAngle }?.second ?: "Front"),
                                    modifier = Modifier.size(68.dp).clip(RoundedCornerShape(RadiusMd)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    Modifier.size(68.dp).background(GlassLight, RoundedCornerShape(RadiusMd)),
                                    contentAlignment = Alignment.Center
                                ) { Icon(Icons.Rounded.Image, contentDescription = null, tint = Mist) }
                            }
                            Column(Modifier.weight(1f)) {
                                Text(rec.optString("date"), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    tr(LOOKMAX_ANGLES.firstOrNull { it.first == selectedAngle }?.second ?: "Front"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Mist
                                )
                            }
                            IconButton(
                                onClick = { store.remove("lookmax_photo", rec.optString("id")) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = tr("Delete photo"), tint = Mist)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun loadLookmaxBitmap(file: File?, maxSide: Int): Bitmap? {
    var bmp by remember(file?.absolutePath, file?.lastModified()) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(file?.absolutePath, file?.lastModified(), maxSide) {
        bmp = if (file == null || !file.isFile) null else withContext(Dispatchers.IO) {
            runCatching {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, opts)
                var sample = 1
                while (maxOf(opts.outWidth / sample, opts.outHeight / sample) > maxSide) sample *= 2
                BitmapFactory.decodeFile(
                    file.absolutePath,
                    BitmapFactory.Options().apply { inSampleSize = sample }
                )
            }.getOrNull()
        }
    }
    return bmp
}

package com.progressone.nativeapp.ui

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.progressone.nativeapp.culture.CultureTextExtractor
import com.progressone.nativeapp.culture.CultureTtsService
import com.progressone.nativeapp.data.LocalStore
import kotlinx.coroutines.launch
import org.json.JSONObject

private val speechRates = listOf(0.8f, 1.0f, 1.25f, 1.5f)

/** Culture module — import offline PDFs and listen with Android TTS in the background. */
@Composable
fun CultureScreen(store: LocalStore) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val revision = store.revision
    val books = remember(revision) {
        store.all("pdf_book").sortedByDescending { it.optString("added") }
    }
    val playback by CultureTtsService.state.collectAsState()
    var status by remember { mutableStateOf("") }
    var deleteCandidate by remember { mutableStateOf<JSONObject?>(null) }

    val importPdf = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            scope.launch {
                val title = queryDisplayName(context, uri).removeSuffix(".pdf").ifBlank { "PDF Document" }
                val totalPages = CultureTextExtractor.pageCount(context, uri).getOrDefault(0)
                val record = LocalStore.obj(
                    "title" to title.take(120),
                    "uri" to uri.toString(),
                    "currentPage" to 0,
                    "totalPages" to totalPages
                )
                if (store.put("pdf_book", record)) {
                    status = tr("PDF added to your library.")
                } else {
                    status = tr("Could not save PDF entry.")
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PageHeading(
                "CULTURE · AUDIO READER",
                "Culture",
                "Read PDF documents aloud offline using Android Text-to-Speech"
            )
        }

        item {
            FrostCard(Modifier.fillMaxWidth(), highlighted = true) {
                Eyebrow(if (playback.isPlaying) "READING ALOUD" else "AUDIO PLAYER", Mint)
                if (playback.bookId.isBlank()) {
                    Text(
                        tr("Select a PDF from your library to start listening in the background."),
                        style = MaterialTheme.typography.bodySmall,
                        color = Mist
                    )
                } else {
                    Text(
                        playback.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Ice
                    )
                    val pageText = if (playback.totalPages > 0) {
                        "${tr("Page")} ${playback.pageIndex + 1} / ${playback.totalPages}"
                    } else "${tr("Page")} ${playback.pageIndex + 1}"
                    Text(
                        "$pageText · ${playback.statusText.ifBlank { tr("Ready") }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Mint
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            CultureTtsService.sendCommand(context, CultureTtsService.ACTION_PREV)
                        }) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = tr("Previous page"))
                        }
                        Button(
                            onClick = {
                                val action = if (playback.isPlaying) CultureTtsService.ACTION_PAUSE
                                else CultureTtsService.ACTION_PLAY
                                CultureTtsService.sendCommand(
                                    context,
                                    action = action,
                                    bookId = playback.bookId,
                                    title = playback.title,
                                    uri = playback.uri,
                                    page = playback.pageIndex,
                                    totalPages = playback.totalPages,
                                    rate = playback.speechRate
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (playback.isPlaying) tr("Pause") else tr("Play"))
                        }
                        IconButton(onClick = {
                            CultureTtsService.sendCommand(context, CultureTtsService.ACTION_NEXT)
                        }) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = tr("Next page"))
                        }
                        IconButton(onClick = {
                            CultureTtsService.sendCommand(context, CultureTtsService.ACTION_STOP)
                        }) {
                            Icon(Icons.Rounded.Stop, contentDescription = tr("Stop"))
                        }
                    }
                    Text(tr("Voice speed"), style = MaterialTheme.typography.labelMedium, color = Mist)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(speechRates) { rate ->
                            FilterChip(
                                selected = playback.speechRate == rate,
                                onClick = {
                                    CultureTtsService.sendCommand(
                                        context,
                                        action = CultureTtsService.ACTION_RATE,
                                        rate = rate
                                    )
                                },
                                label = { Text("${rate}x") }
                            )
                        }
                    }
                    if (playback.currentText.isNotBlank()) {
                        Surface(
                            color = GlassLight,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                playback.currentText.take(600),
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = Mist
                            )
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = { importPdf.launch(arrayOf("application/pdf")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(tr("Import PDF"))
            }
        }

        if (status.isNotBlank()) {
            item {
                Text(status, style = MaterialTheme.typography.bodySmall, color = Mint)
            }
        }

        item {
            SectionHeading("Library", trf("%d documents", books.size))
        }

        if (books.isEmpty()) {
            item {
                EmptyPanel("No PDFs yet", "Import a PDF book or lecture notes to listen offline.") {
                    importPdf.launch(arrayOf("application/pdf"))
                }
            }
        } else {
            items(books, key = { it.optString("id") }) { book ->
                val id = book.optString("id")
                val title = book.optString("title", "PDF")
                val uri = book.optString("uri")
                val savedPage = book.optInt("currentPage", 0)
                val totalPages = book.optInt("totalPages", 0)
                val active = playback.bookId == id && playback.isPlaying
                FrostCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (totalPages > 0) "${tr("Page")} ${savedPage + 1} / $totalPages"
                                else "${tr("Page")} ${savedPage + 1}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Mist
                            )
                        }
                        FilledTonalButton(onClick = {
                            CultureTtsService.sendCommand(
                                context,
                                action = if (active) CultureTtsService.ACTION_PAUSE else CultureTtsService.ACTION_PLAY,
                                bookId = id,
                                title = title,
                                uri = uri,
                                page = savedPage,
                                totalPages = totalPages,
                                rate = playback.speechRate
                            )
                        }) {
                            Icon(
                                if (active) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (active) tr("Pause") else tr("Listen"))
                        }
                        IconButton(onClick = { deleteCandidate = book }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = tr("Delete"))
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    deleteCandidate?.let { book ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text(tr("Remove PDF from library?")) },
            text = { Text(tr("Your original PDF file stays on your device.")) },
            confirmButton = {
                TextButton(onClick = {
                    val id = book.optString("id")
                    if (playback.bookId == id) {
                        CultureTtsService.sendCommand(context, CultureTtsService.ACTION_STOP)
                    }
                    store.remove("pdf_book", id)
                    deleteCandidate = null
                }) { Text(tr("Confirm delete")) }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) { Text(tr("Cancel")) }
            }
        )
    }
}

private fun queryDisplayName(context: android.content.Context, uri: Uri): String {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull().orEmpty().ifBlank { uri.lastPathSegment.orEmpty() }
}

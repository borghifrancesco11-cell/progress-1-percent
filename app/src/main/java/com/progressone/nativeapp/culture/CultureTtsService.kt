package com.progressone.nativeapp.culture

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.content.ContextCompat
import com.progressone.nativeapp.MainActivity
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.ui.AppLocalization
import com.progressone.nativeapp.ui.tr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CulturePlaybackState(
    val bookId: String = "",
    val title: String = "",
    val uri: String = "",
    val pageIndex: Int = 0,
    val totalPages: Int = 0,
    val isPlaying: Boolean = false,
    val speechRate: Float = 1.0f,
    val currentText: String = "",
    val statusText: String = ""
)

/** Foreground media-playback TTS reader for offline PDF books in the Culture module. */
class CultureTtsService : Service(), TextToSpeech.OnInitListener {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingChunks: List<String> = emptyList()
    private var chunkIndex = 0
    private var activeBookUri: String = ""
    private var activeBookId: String = ""

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            tts?.language = AppLocalization.locale
            tts?.setSpeechRate(_state.value.speechRate)
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit
                override fun onDone(utteranceId: String?) {
                    serviceScope.launch { advanceChunk() }
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    serviceScope.launch {
                        _state.value = _state.value.copy(
                            isPlaying = false,
                            statusText = tr("Voice synthesis error.")
                        )
                        updateNotification()
                    }
                }
            })
            if (_state.value.isPlaying && activeBookUri.isNotBlank()) {
                readCurrentPage()
            }
        } else {
            _state.value = _state.value.copy(isPlaying = false, statusText = tr("Android TTS unavailable."))
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundSafe()
        when (intent?.action) {
            ACTION_PLAY -> {
                val bookId = intent.getStringExtra(EXTRA_BOOK_ID).orEmpty()
                val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
                val uri = intent.getStringExtra(EXTRA_URI).orEmpty()
                val page = intent.getIntExtra(EXTRA_PAGE, _state.value.pageIndex)
                val total = intent.getIntExtra(EXTRA_TOTAL_PAGES, _state.value.totalPages)
                val rate = intent.getFloatExtra(EXTRA_RATE, _state.value.speechRate).coerceIn(0.6f, 2.0f)
                if (bookId.isNotBlank()) activeBookId = bookId
                if (uri.isNotBlank()) activeBookUri = uri
                _state.value = _state.value.copy(
                    bookId = activeBookId,
                    title = title.ifBlank { _state.value.title },
                    uri = activeBookUri,
                    pageIndex = page.coerceAtLeast(0),
                    totalPages = total,
                    speechRate = rate,
                    isPlaying = true,
                    statusText = tr("Extracting text…")
                )
                tts?.setSpeechRate(rate)
                if (ttsReady) readCurrentPage()
            }
            ACTION_PAUSE -> {
                tts?.stop()
                _state.value = _state.value.copy(isPlaying = false, statusText = tr("Paused"))
            }
            ACTION_NEXT -> {
                tts?.stop()
                val next = (_state.value.pageIndex + 1).coerceAtMost((_state.value.totalPages - 1).coerceAtLeast(0))
                _state.value = _state.value.copy(pageIndex = next, isPlaying = true)
                persistPage(next)
                if (ttsReady && activeBookUri.isNotBlank()) readCurrentPage()
            }
            ACTION_PREV -> {
                tts?.stop()
                val prev = (_state.value.pageIndex - 1).coerceAtLeast(0)
                _state.value = _state.value.copy(pageIndex = prev, isPlaying = true)
                persistPage(prev)
                if (ttsReady && activeBookUri.isNotBlank()) readCurrentPage()
            }
            ACTION_RATE -> {
                val rate = intent.getFloatExtra(EXTRA_RATE, 1.0f).coerceIn(0.6f, 2.0f)
                _state.value = _state.value.copy(speechRate = rate)
                tts?.setSpeechRate(rate)
            }
            ACTION_STOP -> {
                tts?.stop()
                _state.value = _state.value.copy(isPlaying = false, statusText = "")
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
        }
        updateNotification()
        return START_NOT_STICKY
    }

    private fun readCurrentPage() {
        val current = _state.value
        val uri = runCatching { Uri.parse(activeBookUri) }.getOrNull() ?: return
        serviceScope.launch {
            val res = CultureTextExtractor.extractPageText(applicationContext, uri, current.pageIndex)
            res.onSuccess { extracted ->
                val chunks = CultureTextExtractor.splitForTts(extracted.text)
                if (chunks.isEmpty()) {
                    _state.value = _state.value.copy(
                        totalPages = extracted.totalPages,
                        currentText = "",
                        isPlaying = false,
                        statusText = tr("No readable text on this page.")
                    )
                    updateNotification()
                    return@launch
                }
                pendingChunks = chunks
                chunkIndex = 0
                _state.value = _state.value.copy(
                    pageIndex = extracted.pageIndex,
                    totalPages = extracted.totalPages,
                    currentText = extracted.text.take(2400),
                    statusText = tr("Reading aloud"),
                    isPlaying = true
                )
                persistPage(extracted.pageIndex)
                speakCurrentChunk()
                updateNotification()
            }.onFailure { err ->
                _state.value = _state.value.copy(
                    isPlaying = false,
                    statusText = err.localizedMessage ?: tr("Could not read PDF.")
                )
                updateNotification()
            }
        }
    }

    private fun speakCurrentChunk() {
        if (!_state.value.isPlaying || chunkIndex !in pendingChunks.indices) return
        tts?.language = AppLocalization.locale
        tts?.setSpeechRate(_state.value.speechRate)
        tts?.speak(pendingChunks[chunkIndex], TextToSpeech.QUEUE_FLUSH, null, "culture_${chunkIndex}")
    }

    private fun advanceChunk() {
        if (!_state.value.isPlaying) return
        if (chunkIndex + 1 < pendingChunks.size) {
            chunkIndex++
            speakCurrentChunk()
        } else {
            val s = _state.value
            if (s.totalPages > 0 && s.pageIndex + 1 < s.totalPages) {
                val nextPage = s.pageIndex + 1
                _state.value = s.copy(pageIndex = nextPage)
                persistPage(nextPage)
                readCurrentPage()
            } else {
                _state.value = s.copy(isPlaying = false, statusText = tr("Finished PDF"))
                updateNotification()
            }
        }
    }

    private fun persistPage(pageIndex: Int) {
        if (activeBookId.isBlank()) return
        serviceScope.launch(Dispatchers.IO) {
            runCatching {
                LocalStore(applicationContext).use { store ->
                    val book = store.find("pdf_book", activeBookId) ?: return@use
                    book.put("currentPage", pageIndex)
                    store.put("pdf_book", book)
                }
            }
        }
    }

    private fun startForegroundSafe() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Culture PDF reader", NotificationManager.IMPORTANCE_LOW)
        )
        val n = buildNotification()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIFICATION_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIFICATION_ID, n)
        }
    }

    private fun updateNotification() {
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, buildNotification())
    }

    private fun buildNotification(): Notification {
        val s = _state.value
        val openApp = PendingIntent.getActivity(
            this, 9301,
            Intent(this, MainActivity::class.java).putExtra("extra_route", "culture"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val toggleIntent = Intent(this, CultureTtsService::class.java).apply {
            action = if (s.isPlaying) ACTION_PAUSE else ACTION_PLAY
        }
        val togglePi = PendingIntent.getService(
            this, 9302, toggleIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopPi = PendingIntent.getService(
            this, 9303,
            Intent(this, CultureTtsService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val pageLabel = if (s.totalPages > 0) "${s.pageIndex + 1}/${s.totalPages}" else "${s.pageIndex + 1}"
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(s.title.ifBlank { tr("Culture PDF reader") })
            .setContentText("${tr("Page")} $pageLabel · ${s.statusText.ifBlank { tr("Paused") }}")
            .setContentIntent(openApp)
            .setOngoing(s.isPlaying)
            .addAction(
                Notification.Action.Builder(
                    null,
                    if (s.isPlaying) tr("Pause") else tr("Play"),
                    togglePi
                ).build()
            )
            .addAction(Notification.Action.Builder(null, tr("Stop"), stopPi).build())
            .build()
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "progress_culture_tts"
        private const val NOTIFICATION_ID = 4301
        const val ACTION_PLAY = "com.progressone.nativeapp.culture.PLAY"
        const val ACTION_PAUSE = "com.progressone.nativeapp.culture.PAUSE"
        const val ACTION_NEXT = "com.progressone.nativeapp.culture.NEXT"
        const val ACTION_PREV = "com.progressone.nativeapp.culture.PREV"
        const val ACTION_RATE = "com.progressone.nativeapp.culture.RATE"
        const val ACTION_STOP = "com.progressone.nativeapp.culture.STOP"
        const val EXTRA_BOOK_ID = "book_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_URI = "uri"
        const val EXTRA_PAGE = "page"
        const val EXTRA_TOTAL_PAGES = "total_pages"
        const val EXTRA_RATE = "rate"

        private val _state = MutableStateFlow(CulturePlaybackState())
        val state: StateFlow<CulturePlaybackState> = _state.asStateFlow()

        fun sendCommand(
            context: Context,
            action: String,
            bookId: String = "",
            title: String = "",
            uri: String = "",
            page: Int = 0,
            totalPages: Int = 0,
            rate: Float = 1.0f
        ) {
            val intent = Intent(context, CultureTtsService::class.java).apply {
                this.action = action
                if (bookId.isNotBlank()) putExtra(EXTRA_BOOK_ID, bookId)
                if (title.isNotBlank()) putExtra(EXTRA_TITLE, title)
                if (uri.isNotBlank()) putExtra(EXTRA_URI, uri)
                putExtra(EXTRA_PAGE, page)
                putExtra(EXTRA_TOTAL_PAGES, totalPages)
                putExtra(EXTRA_RATE, rate)
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }
}

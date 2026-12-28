package com.progressone.nativeapp.data

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.content.ContextCompat
import com.progressone.nativeapp.MainActivity
import com.progressone.nativeapp.ui.SocialBlockActivity
import com.progressone.nativeapp.ui.tr
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Opt-in foreground monitor enforcing daily social screen-time limits via UsageStatsManager.
 * Avoids AccessibilityService for better privacy and Play Store policy alignment.
 */
class SocialBlockerService : Service() {
    private val running = AtomicBoolean(false)
    private var worker: Thread? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopMonitoring()
            stopSelf()
            return START_NOT_STICKY
        }
        startForegroundSafe()
        if (running.compareAndSet(false, true)) {
            worker = Thread(::pollLoop, "social-blocker").apply { isDaemon = true; start() }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        stopMonitoring()
        super.onDestroy()
    }

    private fun stopMonitoring() {
        running.set(false)
        worker?.interrupt()
        worker = null
    }

    private fun startForegroundSafe() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Social blocker monitor",
                NotificationManager.IMPORTANCE_LOW
            )
        )
        val openApp = PendingIntent.getActivity(
            this,
            9201,
            Intent(this, MainActivity::class.java).putExtra("extra_route", "social"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle(tr("Social blocker active"))
            .setContentText(tr("Checking daily social screen-time limits locally."))
            .setContentIntent(openApp)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun pollLoop() {
        var lastForegroundPkg: String? = null
        var lastLaunchAt = 0L
        while (running.get()) {
            try {
                val power = getSystemService(PowerManager::class.java)
                if (power?.isInteractive == true && SocialUtils.hasUsagePermission(applicationContext)) {
                    LocalStore(applicationContext).use { store ->
                        val enabled = store.setting("social_blocker_enabled", "false") == "true" &&
                            store.setting("social_master", "true") == "true"
                        if (!enabled) {
                            stopSelf()
                            return
                        }
                        val fg = latestForegroundPackage(applicationContext) ?: lastForegroundPkg
                        if (fg != null) lastForegroundPkg = fg
                        if (fg != null && fg != packageName) {
                            val activeApps = SocialUtils.loadApps(store).filter { it.enabled && it.limitMinutes > 0 }
                            val limits = activeApps.associate { it.packageName to it.limitMinutes }
                            if (fg in limits) {
                                val usage = mapOf(fg to SocialUtils.usageMinutesToday(applicationContext, fg))
                                val now = System.currentTimeMillis()
                                val snoozes = mapOf(
                                    fg to (store.setting("social_snooze_$fg", "0").toLongOrNull() ?: 0L)
                                )
                                val blocked = SocialBlockerLogic.findBlockedPackage(
                                    foregroundPkg = fg,
                                    usageMinutesByPkg = usage,
                                    limitsMinutesByPkg = limits,
                                    snoozeUntilMsByPkg = snoozes,
                                    nowMs = now
                                )
                                if (blocked != null && now - lastLaunchAt > 4_000L) {
                                    lastLaunchAt = now
                                    val label = activeApps.firstOrNull { it.packageName == blocked }?.name ?: blocked
                                    val intent = Intent(applicationContext, SocialBlockActivity::class.java).apply {
                                        addFlags(
                                            Intent.FLAG_ACTIVITY_NEW_TASK or
                                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                                        )
                                        putExtra(SocialBlockActivity.EXTRA_PACKAGE, blocked)
                                        putExtra(SocialBlockActivity.EXTRA_APP_NAME, label)
                                        putExtra(SocialBlockActivity.EXTRA_USED_MINUTES, usage[blocked] ?: 0)
                                        putExtra(SocialBlockActivity.EXTRA_LIMIT_MINUTES, limits[blocked] ?: 0)
                                    }
                                    runCatching { startActivity(intent) }
                                }
                            }
                        }
                    }
                }
                Thread.sleep(2_500L)
            } catch (_: InterruptedException) {
                return
            } catch (_: Exception) {
                try {
                    Thread.sleep(5_000L)
                } catch (_: InterruptedException) {
                    return
                }
            }
        }
    }

    private fun latestForegroundPackage(context: Context): String? {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return null
        val end = System.currentTimeMillis()
        val start = end - 15_000L
        val events = runCatching { usm.queryEvents(start, end) }.getOrNull() ?: return null
        val event = UsageEvents.Event()
        var lastPkg: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                lastPkg = event.packageName
            }
        }
        return lastPkg
    }

    companion object {
        private const val CHANNEL_ID = "progress_social_blocker"
        private const val NOTIFICATION_ID = 4209
        private const val ACTION_STOP = "com.progressone.nativeapp.social.STOP"

        fun syncState(context: Context, store: LocalStore) {
            val shouldRun = store.setting("social_blocker_enabled", "false") == "true" &&
                store.setting("social_master", "true") == "true" &&
                SocialUtils.hasUsagePermission(context)
            val intent = Intent(context, SocialBlockerService::class.java)
            if (shouldRun) {
                runCatching { ContextCompat.startForegroundService(context, intent) }
            } else {
                runCatching { context.stopService(intent) }
            }
        }
    }
}

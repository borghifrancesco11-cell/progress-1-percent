package com.progressone.nativeapp.data

import android.app.job.JobParameters
import android.app.job.JobService
import com.progressone.nativeapp.widget.WidgetUpdater
import kotlinx.coroutines.runBlocking

/**
 * Periodic read-only Health Connect sync job (runs every 6 hours when opted in).
 * Degrades silently when Health Connect is unavailable or permissions are revoked.
 */
class HealthConnectSyncJobService : JobService() {
    @Volatile
    private var cancelled: Boolean = false

    override fun onStartJob(params: JobParameters): Boolean {
        cancelled = false
        val appContext = applicationContext
        Thread({
            var store: LocalStore? = null
            try {
                if (!cancelled) {
                    store = LocalStore(appContext)
                    val enabled = store.setting("hc_auto_sync_enabled", "false") == "true"
                    if (enabled && HealthConnectSync.isAvailable(appContext)) {
                        runBlocking {
                            HealthConnectSync.syncLastDays(appContext, store, days = 7L)
                        }
                        WidgetUpdater.refreshAll(appContext)
                    } else if (!enabled) {
                        HealthConnectSync.reschedule(appContext, store)
                    }
                }
            } catch (_: Exception) {
                // Never crash the background job if Health Connect or OEM services fail.
            } finally {
                runCatching { store?.close() }
                runCatching { jobFinished(params, false) }
            }
        }, "progress1-hc-sync").start()
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        cancelled = true
        return false
    }
}

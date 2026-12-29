package com.progressone.nativeapp.data

import android.app.job.JobParameters
import android.app.job.JobService

/**
 * Periodic offline Gadgetbridge folder sync job (runs every 6 hours when opted in).
 * Degrades silently when folder permission is revoked or no export exists yet.
 */
class GadgetbridgeSyncJobService : JobService() {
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
                    val enabled = store.setting("gb_auto_sync_enabled", "false") == "true"
                    if (enabled) {
                        GadgetbridgeImporter.syncFromFolder(appContext, store, force = false)
                    } else {
                        GadgetbridgeImporter.reschedule(appContext, store)
                    }
                }
            } catch (_: Exception) {
                // Never crash background sync jobs on OEM/SAF errors.
            } finally {
                runCatching { store?.close() }
                runCatching { jobFinished(params, false) }
            }
        }, "progress1-gb-sync").start()
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        cancelled = true
        return false
    }
}

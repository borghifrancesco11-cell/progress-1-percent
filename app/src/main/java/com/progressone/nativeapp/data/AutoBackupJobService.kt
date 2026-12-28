package com.progressone.nativeapp.data

import android.app.job.JobParameters
import android.app.job.JobService

/**
 * Background [JobService] executing periodic local SAF ZIP backups.
 */
class AutoBackupJobService : JobService() {
    @Volatile
    private var cancelled: Boolean = false

    @Volatile
    private var worker: Thread? = null

    override fun onStartJob(params: JobParameters): Boolean {
        cancelled = false
        val appContext = applicationContext
        val thread = Thread({
            var store: LocalStore? = null
            try {
                if (!cancelled) {
                    store = LocalStore(appContext)
                    val enabled = store.setting("auto_backup_enabled", "false") == "true"
                    val treeUri = store.setting("auto_backup_tree_uri", "")
                    if (!cancelled && enabled) {
                        if (AutoBackupScheduler.hasValidTreePermission(appContext, treeUri)) {
                            AutoBackupScheduler.runBackupNow(appContext, store)
                        } else {
                            store.setSetting(
                                "auto_backup_last_error",
                                AutoBackupScheduler.PERMISSION_REVOKED_MESSAGE,
                            )
                            AutoBackupScheduler.reschedule(appContext, store)
                        }
                    }
                }
            } catch (_: Exception) {
                // Errors are recorded in auto_backup_last_error; never crash the background process.
            } finally {
                runCatching { store?.close() }
                worker = null
                runCatching { jobFinished(params, false) }
            }
        }, "progress1-auto-backup")
        worker = thread
        thread.start()
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        cancelled = true
        return false
    }
}

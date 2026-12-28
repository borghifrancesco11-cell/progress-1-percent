package com.progressone.nativeapp.data

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Offline SAF folder backup runner and [JobScheduler] coordinator.
 * Never requires network or charging constraints; all archives stay in the user-chosen SAF folder.
 */
object AutoBackupScheduler {
    const val JOB_ID = 4107
    const val PERMISSION_REVOKED_MESSAGE =
        "Backup folder permission was revoked. Please choose the folder again."

    private val RUN_LOCK = Any()
    private val LAST_RUN_FORMAT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US)

    fun hasValidTreePermission(context: Context, treeUriString: String): Boolean {
        if (treeUriString.isBlank()) return false
        val target = runCatching { Uri.parse(treeUriString) }.getOrNull() ?: return false
        return runCatching {
            context.contentResolver.persistedUriPermissions.any { perm ->
                perm.uri == target && perm.isReadPermission && perm.isWritePermission
            }
        }.getOrDefault(false)
    }

    fun runBackupNow(context: Context, store: LocalStore): Result<String> {
        synchronized(RUN_LOCK) {
            val treeUriString = store.setting("auto_backup_tree_uri", "")
            if (treeUriString.isBlank() || !hasValidTreePermission(context, treeUriString)) {
                store.setSetting("auto_backup_last_error", PERMISSION_REVOKED_MESSAGE)
                return Result.failure(IllegalStateException(PERMISSION_REVOKED_MESSAGE))
            }

            val cr = context.contentResolver
            val treeUri = Uri.parse(treeUriString)
            val treeDocId = try {
                DocumentsContract.getTreeDocumentId(treeUri)
            } catch (e: Exception) {
                val msg = e.message?.takeIf { it.isNotBlank() } ?: PERMISSION_REVOKED_MESSAGE
                store.setSetting("auto_backup_last_error", msg)
                return Result.failure(e)
            }

            val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId)
            val fileName = AutoBackupLogic.formatBackupFileName(LocalDateTime.now())
            val createdUri = try {
                DocumentsContract.createDocument(cr, parentDocUri, "application/zip", fileName)
            } catch (e: Exception) {
                val msg = e.message?.takeIf { it.isNotBlank() }
                    ?: "Could not create backup file in selected folder."
                store.setSetting("auto_backup_last_error", msg)
                return Result.failure(e)
            }
            if (createdUri == null) {
                val msg = "Could not create backup file in selected folder."
                store.setSetting("auto_backup_last_error", msg)
                return Result.failure(IOException(msg))
            }

            try {
                val stream = cr.openOutputStream(createdUri, "w")
                    ?: throw IOException("Could not open backup output stream.")
                stream.use { out ->
                    store.exportArchive(out)
                }
            } catch (e: Exception) {
                runCatching { DocumentsContract.deleteDocument(cr, createdUri) }
                val msg = e.message?.takeIf { it.isNotBlank() } ?: "Automatic backup write failed."
                store.setSetting("auto_backup_last_error", msg)
                return Result.failure(e)
            }

            val keepCount = store.setting(
                "auto_backup_keep_count",
                AutoBackupLogic.DEFAULT_KEEP_COUNT.toString(),
            ).toIntOrNull()?.coerceIn(1, 20) ?: AutoBackupLogic.DEFAULT_KEEP_COUNT

            pruneOldBackups(
                cr = cr,
                treeUri = treeUri,
                treeDocId = treeDocId,
                createdUri = createdUri,
                keepCount = keepCount,
            )

            val lastRun = LocalDateTime.now().format(LAST_RUN_FORMAT)
            store.setSetting("auto_backup_last_run", lastRun)
            store.setSetting("auto_backup_last_error", "")
            return Result.success(fileName)
        }
    }

    private fun pruneOldBackups(
        cr: ContentResolver,
        treeUri: Uri,
        treeDocId: String,
        createdUri: Uri,
        keepCount: Int,
    ) {
        runCatching {
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            )
            val createdDocId = runCatching { DocumentsContract.getDocumentId(createdUri) }.getOrNull()
            val allNames = mutableListOf<String>()
            val docIdsByName = linkedMapOf<String, ArrayDeque<String>>()

            cr.query(childrenUri, projection, null, null, null)?.use { cursor ->
                while (cursor.moveToNext()) {
                    val docId = if (cursor.isNull(0)) null else cursor.getString(0)
                    val displayName = if (cursor.isNull(1)) null else cursor.getString(1)
                    if (docId.isNullOrBlank() || displayName.isNullOrBlank()) continue
                    allNames += displayName
                    val queue = docIdsByName.getOrPut(displayName) { ArrayDeque() }
                    if (docId == createdDocId) {
                        queue.addLast(docId)
                    } else {
                        queue.addFirst(docId)
                    }
                }
            }

            val toPrune = AutoBackupLogic.selectBackupsToPrune(allNames, keepCount)
            for (name in toPrune) {
                val docId = docIdsByName[name]?.removeFirstOrNull() ?: continue
                if (docId == createdDocId) continue
                val targetUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                runCatching { DocumentsContract.deleteDocument(cr, targetUri) }
            }
        }
    }

    fun reschedule(context: Context, store: LocalStore) {
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
        val enabled = store.setting("auto_backup_enabled", "false") == "true"
        val treeUri = store.setting("auto_backup_tree_uri", "")
        if (!enabled || !hasValidTreePermission(context, treeUri)) {
            scheduler.cancel(JOB_ID)
            return
        }

        val days = store.setting("auto_backup_interval_days", "1").toIntOrNull() ?: 1
        val interval = AutoBackupLogic.intervalMillis(days)
        val component = ComponentName(context, AutoBackupJobService::class.java)
        val existing = scheduler.getPendingJob(JOB_ID)
        if (existing != null &&
            existing.isPeriodic &&
            existing.intervalMillis == interval &&
            existing.service == component
        ) {
            return
        }

        val info = JobInfo.Builder(JOB_ID, component)
            .setPeriodic(interval)
            .setPersisted(true)
            .build()
        scheduler.schedule(info)
    }
}

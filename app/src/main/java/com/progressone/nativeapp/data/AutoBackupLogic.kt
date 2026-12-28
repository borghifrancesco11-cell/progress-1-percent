package com.progressone.nativeapp.data

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Pure JVM naming, retention pruning, and cadence math for automatic local ZIP backups.
 */
object AutoBackupLogic {
    const val FILE_PREFIX = "Progress1Percent_auto_"
    const val DEFAULT_KEEP_COUNT = 5
    val FILE_REGEX = Regex("^Progress1Percent_auto_\\d{4}-\\d{2}-\\d{2}_\\d{6}\\.zip$")

    private const val DAY_MILLIS = 86_400_000L
    private val FILE_TIMESTAMP_FORMAT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmmss", Locale.US)

    fun formatBackupFileName(timestamp: LocalDateTime): String =
        "$FILE_PREFIX${FILE_TIMESTAMP_FORMAT.format(timestamp)}.zip"

    /**
     * Returns only auto-backup filenames exceeding the newest [keepCount] archives.
     * Non-matching user files (including manual `.zip` exports) are never returned.
     */
    fun selectBackupsToPrune(
        fileNames: List<String>,
        keepCount: Int = DEFAULT_KEEP_COUNT,
    ): List<String> {
        val safeKeep = keepCount.coerceAtLeast(1)
        return fileNames
            .filter { FILE_REGEX.matches(it) }
            .sortedDescending()
            .drop(safeKeep)
    }

    fun intervalMillis(days: Int): Long =
        if (days <= 1) DAY_MILLIS else 7L * DAY_MILLIS
}

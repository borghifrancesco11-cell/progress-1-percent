package com.progressone.nativeapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class AutoBackupLogicTest {
    @Test
    fun `formatBackupFileName formats deterministic timestamp and matches regex`() {
        val ts = LocalDateTime.of(2026, 12, 28, 9, 5, 3)
        val formatted = AutoBackupLogic.formatBackupFileName(ts)
        assertEquals("Progress1Percent_auto_2026-12-28_090503.zip", formatted)
        assertTrue(formatted.startsWith(AutoBackupLogic.FILE_PREFIX))
        assertTrue(AutoBackupLogic.FILE_REGEX.matches(formatted))
    }

    @Test
    fun `FILE_REGEX accepts only exact automatic backup ZIP names`() {
        assertTrue(AutoBackupLogic.FILE_REGEX.matches("Progress1Percent_auto_2026-01-02_000000.zip"))
        assertTrue(AutoBackupLogic.FILE_REGEX.matches("Progress1Percent_auto_2026-12-31_235959.zip"))

        assertFalse(AutoBackupLogic.FILE_REGEX.matches("progress1-native-backup.zip"))
        assertFalse(AutoBackupLogic.FILE_REGEX.matches("Progress1Percent_auto_2026-12-28_090503.json"))
        assertFalse(AutoBackupLogic.FILE_REGEX.matches("Progress1Percent_auto_2026-12-28_090503.zip.tmp"))
        assertFalse(AutoBackupLogic.FILE_REGEX.matches("copy_Progress1Percent_auto_2026-12-28_090503.zip"))
        assertFalse(AutoBackupLogic.FILE_REGEX.matches("Progress1Percent_auto_2026-12-28_0905.zip"))
        assertFalse(AutoBackupLogic.FILE_REGEX.matches("Progress1Percent_auto_26-12-28_090503.zip"))
        assertFalse(AutoBackupLogic.FILE_REGEX.matches("Progress1Percent_auto_2026-12-28_090503 (1).zip"))
        assertFalse(AutoBackupLogic.FILE_REGEX.matches("notes.txt"))
        assertFalse(AutoBackupLogic.FILE_REGEX.matches(""))
    }

    @Test
    fun `selectBackupsToPrune keeps newest N auto backups and ignores unrelated files`() {
        val files = listOf(
            "AAA_important_archive.zip",
            "progress1-native-backup.zip",
            "Progress1Percent_auto_2026-12-23_080000.zip",
            "tax_documents_2026.pdf",
            "Progress1Percent_auto_2026-12-28_080000.zip",
            "Progress1Percent_auto_2026-12-21_080000.zip",
            "Progress1Percent_auto_2026-12-26_080000.zip",
            "Progress1Percent_auto_2026-12-25_080000.zip",
            "Progress1Percent_auto_2026-12-22_080000.zip",
            "Progress1Percent_auto_2026-12-27_080000.zip",
            "Progress1Percent_auto_2020-01-01_000000.txt",
            "zzz_photos.zip",
        )

        val pruned = AutoBackupLogic.selectBackupsToPrune(files, keepCount = 5)
        assertEquals(
            listOf(
                "Progress1Percent_auto_2026-12-22_080000.zip",
                "Progress1Percent_auto_2026-12-21_080000.zip",
            ),
            pruned,
        )
    }

    @Test
    fun `selectBackupsToPrune handles fewer than or equal to keepCount and coerces non-positive counts`() {
        val threeBackupsAndUserFiles = listOf(
            "manual-backup.zip",
            "Progress1Percent_auto_2026-12-26_100000.zip",
            "Progress1Percent_auto_2026-12-28_100000.zip",
            "Progress1Percent_auto_2026-12-27_100000.zip",
            "readme.md",
        )

        assertTrue(AutoBackupLogic.selectBackupsToPrune(threeBackupsAndUserFiles).isEmpty())
        assertTrue(AutoBackupLogic.selectBackupsToPrune(threeBackupsAndUserFiles, keepCount = 3).isEmpty())

        assertEquals(
            listOf(
                "Progress1Percent_auto_2026-12-27_100000.zip",
                "Progress1Percent_auto_2026-12-26_100000.zip",
            ),
            AutoBackupLogic.selectBackupsToPrune(threeBackupsAndUserFiles, keepCount = 0),
        )
        assertEquals(
            listOf(
                "Progress1Percent_auto_2026-12-27_100000.zip",
                "Progress1Percent_auto_2026-12-26_100000.zip",
            ),
            AutoBackupLogic.selectBackupsToPrune(threeBackupsAndUserFiles, keepCount = -4),
        )
    }

    @Test
    fun `intervalMillis maps daily and weekly cadences`() {
        assertEquals(86_400_000L, AutoBackupLogic.intervalMillis(1))
        assertEquals(86_400_000L, AutoBackupLogic.intervalMillis(0))
        assertEquals(86_400_000L, AutoBackupLogic.intervalMillis(-3))
        assertEquals(7L * 86_400_000L, AutoBackupLogic.intervalMillis(7))
        assertEquals(7L * 86_400_000L, AutoBackupLogic.intervalMillis(2))
    }
}

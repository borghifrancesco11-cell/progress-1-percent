package com.progressone.nativeapp

import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.progressone.nativeapp.data.GadgetbridgeImporter
import com.progressone.nativeapp.data.HealthConnectSync
import com.progressone.nativeapp.data.LocalStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.ZoneId
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Instrumented verification of real Gadgetbridge SQLite DB & ZIP archive imports. */
@RunWith(AndroidJUnit4::class)
class GadgetbridgeImporterInstrumentedTest {

    @Test
    fun importsSqliteAndZipAndDeduplicatesOnReimport() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val dbFile = File.createTempFile("gb_fixture_", ".db", context.cacheDir)
        val zipFile = File.createTempFile("gb_fixture_", ".zip", context.cacheDir)
        val store = LocalStore(context)
        try {
            val sqlite = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
            sqlite.use { db ->
                db.execSQL("CREATE TABLE DEVICE (_id INTEGER PRIMARY KEY, NAME TEXT, MODEL TEXT, ALIAS TEXT)")
                db.execSQL("INSERT INTO DEVICE (_id, NAME, MODEL, ALIAS) VALUES (1, 'Mi Smart Band 8', 'M2239B1', 'Mi Band 8')")

                db.execSQL(
                    "CREATE TABLE BASE_ACTIVITY_SUMMARY (_id INTEGER PRIMARY KEY, DEVICE_ID INTEGER, NAME TEXT, " +
                        "START_TIME INTEGER, END_TIME INTEGER, ACTIVITY_KIND INTEGER, SUMMARY_DATA TEXT)"
                )
                val runStart = today.atTime(7, 30).atZone(zone).toEpochSecond()
                val runEnd = today.atTime(8, 10).atZone(zone).toEpochSecond()
                db.execSQL(
                    "INSERT INTO BASE_ACTIVITY_SUMMARY VALUES (42, 1, '', $runStart, $runEnd, 32, " +
                        "'{\"calories\":380,\"distance\":6400}')"
                )

                db.execSQL(
                    "CREATE TABLE MI_BAND_ACTIVITY_SAMPLE (TIMESTAMP INTEGER, DEVICE_ID INTEGER, " +
                        "RAW_INTENSITY INTEGER, STEPS INTEGER, RAW_KIND INTEGER, HEART_RATE INTEGER)"
                )
                val sleepStart = today.minusDays(1).atTime(23, 0).atZone(zone).toEpochSecond()
                for (m in 0 until 360) {
                    val kind = if (m in 60..140) 123 else 121
                    val hr = 52 + (m % 5)
                    db.execSQL("INSERT INTO MI_BAND_ACTIVITY_SAMPLE VALUES (${sleepStart + m * 60}, 1, 5, 0, $kind, $hr)")
                }
                val walkStart = today.atTime(10, 0).atZone(zone).toEpochSecond()
                db.execSQL("INSERT INTO MI_BAND_ACTIVITY_SAMPLE VALUES ($walkStart, 1, 40, 2400, 16, 98)")
                db.execSQL("INSERT INTO MI_BAND_ACTIVITY_SAMPLE VALUES (${walkStart + 600}, 1, 40, 1850, 16, 104)")
            }

            ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
                zos.putNextEntry(ZipEntry("export/Gadgetbridge.db"))
                dbFile.inputStream().use { it.copyTo(zos) }
                zos.closeEntry()
            }

            val first = GadgetbridgeImporter.importFromSqliteFile(dbFile, store, days = 7L, zoneId = zone).getOrThrow()
            assertEquals("Mi Band 8", first.deviceName)
            assertEquals(1, first.sleepImported)
            assertEquals(1, first.workoutsImported)
            assertTrue(first.biometricsImported >= 1)
            assertEquals(4250L, first.todaySteps)
            assertTrue(store.all("sleep").any { it.optString("source") == "gadgetbridge" && HealthConnectSync.isWatchEntry(it) })
            assertTrue(store.all("gym_workout").any { it.optString("source") == "gadgetbridge" && it.optString("name") == "Running" })

            // Re-importing the exact same data via ZIP must skip duplicates cleanly
            val second = GadgetbridgeImporter.importFromUri(context, store, Uri.fromFile(zipFile), days = 7L).getOrThrow()
            assertEquals(0, second.sleepImported)
            assertEquals(0, second.workoutsImported)
            assertTrue(second.skippedDuplicates >= 2)
        } finally {
            store.close()
            dbFile.delete()
            zipFile.delete()
        }
    }
}

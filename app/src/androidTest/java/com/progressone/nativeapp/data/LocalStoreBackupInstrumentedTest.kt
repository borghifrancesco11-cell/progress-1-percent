package com.progressone.nativeapp.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

/** Device-level coverage for the SQLite/media side of the streaming backup format. */
@RunWith(AndroidJUnit4::class)
class LocalStoreBackupInstrumentedTest {
    @Test
    fun incompleteAndImplausibleRecordsAreRejected() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = LocalStore(context)
        try {
            val taskId = "invalid-task-${UUID.randomUUID()}"
            val sleepId = "invalid-sleep-${UUID.randomUUID()}"
            val transactionId = "invalid-transaction-${UUID.randomUUID()}"
            store.put("task", LocalStore.obj("id" to taskId, "done" to false))
            store.put("sleep", LocalStore.obj(
                "id" to sleepId,
                "date" to "2026-02-30",
                "bed" to "23:00",
                "wake" to "07:00",
                "minutes" to 480.0,
                "quality" to 4.0,
            ))
            store.put("transaction", LocalStore.obj(
                "id" to transactionId,
                "type" to "expense",
                "title" to "Overflow",
                "amount" to "1e309",
                "date" to "2026-11-24",
            ))

            assertEquals(null, store.find("task", taskId))
            assertEquals(null, store.find("sleep", sleepId))
            assertEquals(null, store.find("transaction", transactionId))
        } finally {
            store.close()
        }
    }

    @Test
    fun oversizedReferencedPhotoFailsExportBeforeWritingArchive() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = LocalStore(context)
        val id = "oversized-photo-${UUID.randomUUID()}"
        val photoName = "oversized_${UUID.randomUUID()}.jpg"

        try {
            val photo = store.photoFile(photoName)
            assertNotNull(photo)
            photo!!.writeBytes(ByteArray(BackupArchive.MAX_PHOTO_BYTES.toInt() + 1))
            store.put(
                "garment",
                LocalStore.obj(
                    "id" to id,
                    "name" to "Oversized photo",
                    "category" to "test",
                    "photo" to photoName,
                ),
            )

            val output = ByteArrayOutputStream()
            val failure = runCatching { store.exportArchive(output) }.exceptionOrNull()
            assertNotNull("An oversized referenced photo must abort the export", failure)
            assertTrue("The failed export must not emit a partial archive", output.size() == 0)
        } finally {
            store.remove("garment", id)
            store.photoFile(photoName)?.delete()
            store.close()
        }
    }

    @Test
    fun largeMultiPhotoArchiveRoundTripsAndFailedImportKeepsCurrentData() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = LocalStore(context)
        val createdIds = mutableListOf<String>()
        val createdPhotos = mutableListOf<String>()
        val sentinelId = "backup-sentinel-${UUID.randomUUID()}"

        try {
            val photoCount = 48
            repeat(photoCount) { index ->
                val id = "backup-test-${UUID.randomUUID()}"
                val photoName = "backup_test_${UUID.randomUUID()}.jpg"
                val photo = store.photoFile(photoName)
                assertNotNull(photo)
                var seed = index + 1
                val bytes = ByteArray(256 * 1024) {
                    seed = seed * 1_664_525 + 1_013_904_223
                    (seed ushr 24).toByte()
                }
                photo!!.writeBytes(bytes)
                createdIds += id
                createdPhotos += photoName
                store.put(
                    "garment",
                    LocalStore.obj(
                        "id" to id,
                        "name" to "Backup garment $index",
                        "category" to "test",
                        "photo" to photoName,
                    ),
                )
            }

            val archiveBytes = ByteArrayOutputStream().also { output ->
                store.exportArchive(output)
            }.toByteArray()
            assertTrue("The representative archive must exceed 10 MiB", archiveBytes.size > 10L * 1024L * 1024L)

            val staging = File(context.cacheDir, "backup-inspection-${UUID.randomUUID()}")
            BackupArchive.extract(ByteArrayInputStream(archiveBytes), staging).use { extracted ->
                val data = JSONObject(extracted.dataFile.readText())
                val entities = data.getJSONObject("entities")
                val referencedPhotos = linkedSetOf<String>()
                for (type in listOf("garment", "food")) {
                    val records = entities.getJSONArray(type)
                    for (index in 0 until records.length()) {
                        val record = records.getJSONObject(index)
                        for (field in listOf("photo", "sourcePhoto")) {
                            val photo = record.optString(field)
                            if (photo.isNotBlank()) referencedPhotos += photo
                        }
                    }
                }
                val manifestPhotos = extracted.manifest.getJSONArray("photos").let { photos ->
                    (0 until photos.length()).mapTo(linkedSetOf()) { index ->
                        photos.getJSONObject(index).getString("name")
                    }
                }
                assertEquals("JSON references and manifest photos differ", referencedPhotos, manifestPhotos)
            }

            store.importArchive(ByteArrayInputStream(archiveBytes))
            createdIds.forEach { id ->
                assertNotNull("Imported garment $id is missing", store.find("garment", id))
            }

            // A malformed import must not replace the data restored by the valid archive.
            store.put("task", LocalStore.obj("id" to sentinelId, "name" to "Keep me", "done" to false))
            runCatching {
                store.importArchive(ByteArrayInputStream("not-a-zip".toByteArray()))
            }.onFailure { /* expected */ }
            assertNotNull("A failed import changed the current database", store.find("task", sentinelId))
            assertEquals(photoCount, createdIds.count { store.find("garment", it) != null })
        } finally {
            createdIds.forEach { store.remove("garment", it) }
            store.remove("task", sentinelId)
            createdPhotos.forEach { store.photoFile(it)?.delete() }
            store.close()
        }
    }

    @Test
    fun workoutPlanRoundTripsPhysiquePhotosAreOptInAndApiKeyNeverExported() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = LocalStore(context)
        val planId = "wp-backup-${UUID.randomUUID()}"
        val physiqueId = "phys-backup-${UUID.randomUUID()}"
        val physiquePhotoName = "physique_${UUID.randomUUID()}.jpg"
        val fakeSecret = "sk-test-secret-never-export-12345"

        try {
            // Seed workout plan, physique photo and AI API key
            val plan = WorkoutPlan(
                id = planId,
                name = "Backup Test Plan",
                goal = "strength",
                daysPerWeek = 1,
                source = "ocr",
                createdDate = "2026-12-28",
                days = listOf(
                    WorkoutPlanDay(
                        title = "Push Day",
                        exercises = listOf(WorkoutPlanExercise("Bench Press", 4, "8-10", 90)),
                    )
                ),
            )
            assertTrue(store.put("workout_plan", WorkoutPlanValidator.toJson(plan)))

            val physFile = store.photoFile(physiquePhotoName)!!
            physFile.parentFile?.mkdirs()
            physFile.writeBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xD9.toByte()))
            assertTrue(
                store.put(
                    "physique_photo",
                    LocalStore.obj(
                        "id" to physiqueId,
                        "angle" to "front",
                        "date" to "2026-12-28",
                        "photo" to physiquePhotoName,
                    ),
                )
            )
            store.setSetting("ai_api_key", fakeSecret)

            // Local cleanup must preserve private physique photos
            store.cleanupOrphanedPhotos()
            assertTrue("Local physique photo must survive orphan cleanup", physFile.isFile)

            // Default export (opt-in OFF): physique_photo excluded, workout_plan included, ai_api_key excluded
            store.setSetting("backup_include_physique_photos", "false")
            val defaultArchive = ByteArrayOutputStream().also { store.exportArchive(it) }.toByteArray()
            val staging1 = File(context.cacheDir, "phys-check-off-${UUID.randomUUID()}")
            BackupArchive.extract(ByteArrayInputStream(defaultArchive), staging1).use { extracted ->
                val raw = extracted.dataFile.readText()
                assertTrue("API key must NEVER appear in exported archive", !raw.contains(fakeSecret))
                assertTrue("API key field must NEVER appear in settings", !raw.contains("ai_api_key"))
                val data = JSONObject(raw)
                val entities = data.getJSONObject("entities")
                assertEquals(0, entities.getJSONArray("physique_photo").length())
                assertTrue(!extracted.photos.containsKey(physiquePhotoName))
                val plans = entities.getJSONArray("workout_plan")
                assertTrue((0 until plans.length()).any { plans.getJSONObject(it).optString("id") == planId })
            }

            // Opt-in ON: physique_photo + file included, ai_api_key STILL excluded
            store.setSetting("backup_include_physique_photos", "true")
            val optInArchive = ByteArrayOutputStream().also { store.exportArchive(it) }.toByteArray()
            val staging2 = File(context.cacheDir, "phys-check-on-${UUID.randomUUID()}")
            BackupArchive.extract(ByteArrayInputStream(optInArchive), staging2).use { extracted ->
                val raw = extracted.dataFile.readText()
                assertTrue("API key must NEVER appear even with physique opt-in", !raw.contains(fakeSecret))
                val entities = JSONObject(raw).getJSONObject("entities")
                val physArr = entities.getJSONArray("physique_photo")
                assertTrue((0 until physArr.length()).any { physArr.getJSONObject(it).optString("id") == physiqueId })
                assertTrue(extracted.photos.containsKey(physiquePhotoName))
            }

            // Round-trip restore keeps workout_plan and physique_photo
            store.importArchive(ByteArrayInputStream(optInArchive))
            assertNotNull("workout_plan missing after restore", store.find("workout_plan", planId))
            assertNotNull("physique_photo missing after opt-in restore", store.find("physique_photo", physiqueId))
        } finally {
            store.remove("workout_plan", planId)
            store.remove("physique_photo", physiqueId)
            store.photoFile(physiquePhotoName)?.delete()
            store.setSetting("backup_include_physique_photos", "false")
            store.setSetting("ai_api_key", "")
            store.close()
        }
    }

    @Test
    fun legacyLookmaxBackupImportsSafelyWithoutUnreferencedPhotoCrash() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = LocalStore(context)
        val tempDir = File(context.cacheDir, "legacy-lm-${UUID.randomUUID()}").apply { mkdirs() }
        val legacyPhotoName = "lookmax_${UUID.randomUUID()}.jpg"
        val trackerId = "trk-${UUID.randomUUID()}"

        try {
            val dataFile = File(tempDir, "data.json")
            val payload = JSONObject()
                .put("format", BackupArchive.DATA_FORMAT)
                .put("version", 1)
                .put("exportedAt", System.currentTimeMillis())
                .put(
                    "entities",
                    JSONObject()
                        .put(
                            "tracker",
                            JSONArray().put(
                                JSONObject().put("id", trackerId).put("name", "Read daily").put("type", "habit")
                            )
                        )
                        .put(
                            "lookmax_item",
                            JSONArray().put(
                                JSONObject()
                                    .put("id", "lm-legacy-1")
                                    .put("title", "Legacy step")
                                    .put("period", "am")
                                    .put("category", "skincare")
                            )
                        )
                        .put(
                            "lookmax_photo",
                            JSONArray().put(
                                JSONObject()
                                    .put("id", "lm-photo-1")
                                    .put("angle", "front")
                                    .put("date", "2026-12-29")
                                    .put("photo", legacyPhotoName)
                            )
                        )
                )
                .put("entries", JSONArray())
                .put(
                    "settings",
                    JSONObject()
                        .put("backup_include_lookmax_photos", "true")
                        .put("lookmax_consent_accepted", "true")
                )
            dataFile.writeText(payload.toString())

            val photoFile = File(tempDir, legacyPhotoName)
            photoFile.writeBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xD9.toByte()))
            val archiveBytes = ByteArrayOutputStream().also { out ->
                BackupArchive.write(out, dataFile, listOf(BackupArchive.PhotoSource(legacyPhotoName, photoFile)))
            }.toByteArray()

            store.importArchive(ByteArrayInputStream(archiveBytes))

            assertNotNull("Valid tracker from legacy archive must restore", store.find("tracker", trackerId))
            assertTrue(store.all("lookmax_item").isEmpty())
            assertTrue(store.all("lookmax_photo").isEmpty())
            assertTrue(
                "Legacy lookmax photo must not be promoted into app media storage",
                !(store.photoFile(legacyPhotoName)?.exists() ?: false)
            )
            assertEquals("", store.setting("backup_include_lookmax_photos", ""))
            assertEquals("", store.setting("lookmax_consent_accepted", ""))
        } finally {
            store.remove("tracker", trackerId)
            store.photoFile(legacyPhotoName)?.delete()
            tempDir.deleteRecursively()
            store.close()
        }
    }

    @Test
    fun knowledgeProgressRoundTripPreservesBookmarkAndQuiz() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = LocalStore(context)
        val completedId = "phil_control"
        val bookmarkOnlyId = "sci_entropy"
        try {
            KnowledgeEngine.saveLessonResult(store, completedId, "2026-12-29", quizScore = 3, quizTotal = 3, bookmarked = true, note = "Focus on what is in my control")
            KnowledgeEngine.toggleBookmark(store, bookmarkOnlyId)

            val archiveBytes = ByteArrayOutputStream().also { store.exportArchive(it) }.toByteArray()
            store.remove("knowledge_progress", completedId)
            store.remove("knowledge_progress", bookmarkOnlyId)

            store.importArchive(ByteArrayInputStream(archiveBytes))

            val restoredDone = store.find("knowledge_progress", completedId)
            assertNotNull(restoredDone)
            assertTrue(restoredDone!!.optBoolean("completed"))
            assertEquals(3, restoredDone.optInt("quizScore"))
            assertEquals(3, restoredDone.optInt("quizTotal"))
            assertTrue(restoredDone.optBoolean("bookmarked"))
            assertEquals("Focus on what is in my control", restoredDone.optString("note"))

            val restoredSaved = store.find("knowledge_progress", bookmarkOnlyId)
            assertNotNull(restoredSaved)
            assertTrue(restoredSaved!!.optBoolean("bookmarked"))
        } finally {
            store.remove("knowledge_progress", completedId)
            store.remove("knowledge_progress", bookmarkOnlyId)
            store.close()
        }
    }
}

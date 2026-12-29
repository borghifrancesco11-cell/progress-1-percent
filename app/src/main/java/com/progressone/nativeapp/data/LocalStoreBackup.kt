package com.progressone.nativeapp.data

import com.progressone.nativeapp.ai.AiSettings
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.io.PushbackInputStream
import java.util.Base64
import java.util.UUID

internal class LocalStoreBackup(private val store: LocalStore) {

    /** Removed v2.2.0 entity types accepted on import so old archives never crash media validation. */
    private val legacyIgnoredTypes = setOf("lookmax_item", "lookmax_photo")

    /** Sensitive physique progress photos are excluded from exports unless explicitly opted in. */
    private fun includePhysiquePhotos(): Boolean =
        store.setting("backup_include_physique_photos", "false") == "true"

    private fun shouldExportEntityType(type: String, includePhysique: Boolean): Boolean =
        when (type) {
            "physique_photo" -> includePhysique
            else -> true
        }

    /**
     * Exports the current data as a streaming ZIP archive.  Only photos which
     * are actually referenced by persisted garment/food records are included;
     * orphaned camera files and temporary files are intentionally ignored.
     */
    fun exportArchive(output: OutputStream) {
        val snapshot = createExportSnapshot()
        try {
            // The ZIP is written from immutable staging files after the data and
            // photo snapshot has been completed.  A slow SAF provider therefore
            // cannot block normal record mutations.
            BackupArchive.write(output, snapshot.dataFile, snapshot.photos)
        } finally {
            snapshot.directory.deleteRecursively()
        }
    }

    private data class ExportSnapshot(
        val directory: File,
        val dataFile: File,
        val photos: List<BackupArchive.PhotoSource>
    )

    /**
     * Captures records and every referenced photo while holding the global
     * media lock.  The staged files are never mutated afterwards, so their
     * manifest checksums and ZIP members always describe the same bytes.
     */
    private fun createExportSnapshot(): ExportSnapshot = synchronized(LocalStore.MEDIA_LOCK) {
        val directory = File(store.cacheDirectory, "progress1-export-${UUID.randomUUID()}")
        check(directory.mkdirs()) { "Cannot create backup snapshot directory" }
        try {
            val dataFile = File(directory, "data.json")
            writeDataSnapshot(dataFile)

            val photosDirectory = File(directory, "photos").apply {
                check(mkdirs()) { "Cannot create backup photo snapshot directory" }
            }
            val stagedPhotos = collectReferencedPhotos().map { source ->
                val target = File(photosDirectory, source.name)
                copyPhotoSnapshot(source.file, target, source.name)
                BackupArchive.PhotoSource(source.name, target)
            }
            ExportSnapshot(directory, dataFile, stagedPhotos)
        } catch (t: Throwable) {
            directory.deleteRecursively()
            throw t
        }
    }

    private fun copyPhotoSnapshot(source: File, target: File, name: String) {
        val expectedSize = source.length()
        require(expectedSize <= BackupArchive.MAX_PHOTO_BYTES) { "Photo too large: $name" }
        var copied = 0L
        source.inputStream().buffered().use { input ->
            FileOutputStream(target).use { output ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    copied += count
                    require(copied <= BackupArchive.MAX_PHOTO_BYTES) { "Photo too large: $name" }
                    output.write(buffer, 0, count)
                }
                output.fd.sync()
            }
        }
        require(copied == expectedSize) { "Photo changed during backup: $name" }
    }

    /**
     * Imports a ZIP archive.  The archive is fully validated and its photos
     * are staged before the SQLite transaction starts.  The transaction and
     * media promotion are rolled back on failure, leaving the old user data
     * and old photos intact.
     */
    fun importArchive(input: InputStream): String {
        val staging = File(store.cacheDirectory, "progress1-import-${UUID.randomUUID()}")
        try {
            val archive = BackupArchive.extract(input, staging)
            val payload = try {
                NativeBackupReader.read(archive.dataFile, LocalStore.TYPES.toSet() + legacyIgnoredTypes)
            } catch (e: Exception) {
                throw IllegalArgumentException("Invalid backup data.json", e)
            }
            val ignoredLegacyPhotos = payload.entities["lookmax_photo"].orEmpty()
                .flatMap { record ->
                    LocalStoreValidation.PHOTO_FIELDS.mapNotNull { field ->
                        record.optString(field).trim().takeIf { it.isNotBlank() && BackupArchive.isSafePhotoName(it) }
                    }
                }
                .toSet()
            val prepared = prepareNativePayload(payload)
            val activeArchivePhotos = archive.photos.filterKeys { it !in ignoredLegacyPhotos }
            validateArchiveMedia(prepared, activeArchivePhotos.keys)
            applyPreparedData(prepared, activeArchivePhotos)
            return "Native archive restored"
        } finally {
            staging.deleteRecursively()
        }
    }

    /**
     * Detects a ZIP archive or a legacy JSON document without buffering the
     * complete input.  Legacy JSON remains supported for migration purposes.
     */
    fun importBackupOrLegacy(input: InputStream): String {
        val pushback = PushbackInputStream(input, 8)
        val magic = ByteArray(4)
        var read = 0
        while (read < magic.size) {
            val count = pushback.read(magic, read, magic.size - read)
            if (count < 0) break
            read += count
        }
        if (read > 0) pushback.unread(magic, 0, read)
        val isZip = read >= 2 && magic[0] == 'P'.code.toByte() && magic[1] == 'K'.code.toByte()
        return if (isZip) importArchive(pushback) else {
            val text = pushback.bufferedReader(Charsets.UTF_8).use { it.readText() }
            importJson(text)
        }
    }

    /**
     * Legacy JSON import.  The 60 MB character limit applies only to this
     * legacy text format; the v1 ZIP archive has its own byte limits.
     */
    fun importJson(source: String): String {
        require(source.length <= 60_000_000) { "Backup is too large (max 60 MB)." }
        val root = try { JSONObject(source) } catch (e: Exception) {
            throw IllegalArgumentException("Invalid backup JSON", e)
        }
        val native = root.optString("format") == BackupArchive.DATA_FORMAT
        val legacyMain = root.optJSONObject("progressiOne")
        val legacyTracker = root.optJSONObject("progressiLocal") ?: if (root.has("items") && root.has("tasks")) root else null
        if (!native && legacyMain == null && legacyTracker == null) {
            throw IllegalArgumentException("Unsupported backup format")
        }
        if (native) require(root.optJSONObject("entities") != null) { "Missing records" }
        if (legacyMain != null) require(legacyMain.optJSONArray("wardrobe") != null) { "Invalid Progress 1% backup" }
        if (legacyTracker != null) require(legacyTracker.optJSONArray("items") != null) { "Invalid tracker backup" }

        val bundle = if (native) prepareNativeBundle(root) else prepareLegacyBundle(root, legacyMain, legacyTracker)
        val mediaDirectory = File(store.cacheDirectory, "progress1-legacy-media-${UUID.randomUUID()}")
        try {
            mediaDirectory.mkdirs()
            val mediaFiles = bundle.mediaBytes.mapValues { (name, bytes) ->
                File(mediaDirectory, name).also { it.writeBytes(bytes) }
            }
            val prepared = bundle.prepared
            removeMissingPhotoReferences(prepared, mediaFiles.keys)
            applyPreparedData(prepared, mediaFiles)
            return if (native) "Native backup restored" else "Previous app backup imported"
        } finally {
            mediaDirectory.deleteRecursively()
        }
    }

    /**
     * Kept for source compatibility with older integrations.  New exports use
     * [exportArchive], which is binary, readable and does not Base64-encode
     * photos.  This legacy view intentionally contains records and settings,
     * but not an unbounded photo payload.
     */
    fun exportJson(): String {
        val root = JSONObject()
        root.put("format", BackupArchive.DATA_FORMAT)
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())
        val includePhysique = includePhysiquePhotos()
        val groups = JSONObject()
        for (type in LocalStore.TYPES) {
            val array = JSONArray()
            if (shouldExportEntityType(type, includePhysique)) {
                store.all(type).forEach { array.put(it) }
            }
            groups.put(type, array)
        }
        root.put("entities", groups)
        val logs = JSONArray()
        store.entries().forEach { e -> logs.put(JSONObject().apply {
            put("ownerId", e.ownerId); put("date", e.date); put("value", e.value)
            put("status", e.status); put("notes", e.notes)
        }) }
        root.put("entries", logs)
        val settings = JSONObject()
        store.readableDatabase.query("settings", arrayOf("key", "value"), null, null, null, null, null).use { c ->
            while (c.moveToNext()) {
                val key = c.getString(0)
                if (key in AiSettings.BACKUP_EXCLUDED_KEYS) continue
                settings.put(key, c.getString(1))
            }
        }
        root.put("settings", settings)
        root.put("photos", JSONObject())
        return root.toString(2)
    }

    private data class PreparedData(
        val entities: Map<String, List<JSONObject>>,
        val entries: List<LocalStore.Entry>,
        val settings: Map<String, String>
    )

    private data class PreparedBundle(
        val prepared: PreparedData,
        val mediaBytes: Map<String, ByteArray>
    )

    private fun preparedEntity(source: JSONObject): JSONObject {
        val copy = JSONObject(source.toString())
        if (copy.optString("id").trim().isBlank()) copy.put("id", LocalStore.freshId())
        return copy
    }

    private fun prepareNativeBundle(root: JSONObject): PreparedBundle {
        val prepared = prepareNativeData(root)
        val media = linkedMapOf<String, ByteArray>()
        val photos = root.optJSONObject("photos") ?: JSONObject()
        val keys = photos.keys()
        while (keys.hasNext()) {
            val name = keys.next()
            if (!BackupArchive.isSafePhotoName(name)) continue
            val encoded = photos.optString(name)
            val bytes = decodeBase64(encoded) ?: continue
            if (bytes.size > BackupArchive.MAX_PHOTO_BYTES) continue
            media[name] = bytes
        }
        return PreparedBundle(prepared, media)
    }

    private fun prepareLegacyBundle(
        root: JSONObject,
        legacyMain: JSONObject?,
        legacyTracker: JSONObject?
    ): PreparedBundle {
        val entities = linkedMapOf<String, MutableList<JSONObject>>()
        val entries = mutableListOf<LocalStore.Entry>()
        val settings = linkedMapOf<String, String>()
        val media = linkedMapOf<String, ByteArray>()

        if (legacyMain != null) {
            val maps = mapOf(
                "wardrobe" to "garment", "outfits" to "outfit", "wears" to "wear",
                "packing" to "packing", "wishlist" to "wishlist", "subjects" to "subject",
                "grades" to "grade", "exams" to "exam", "transactions" to "transaction"
            )
            for ((old, kind) in maps) {
                val rows = legacyMain.optJSONArray(old) ?: continue
                for (i in 0 until rows.length()) {
                    val item = rows.optJSONObject(i) ?: continue
                    if (kind == "garment") extractLegacyPhoto(item, media)
                    val clean = LocalStoreValidation.sanitizeEntity(kind, preparedEntity(item)) ?: continue
                    entities.getOrPut(kind) { mutableListOf() }.add(clean)
                }
            }
            val legacySettings = legacyMain.optJSONObject("settings") ?: JSONObject()
            val settingKeys = legacySettings.keys()
            while (settingKeys.hasNext()) {
                val key = settingKeys.next()
                val value = legacySettings.opt(key)
                if (value == null || value == JSONObject.NULL) continue
                val clean = LocalStoreValidation.sanitizeSetting(key, value.toString()) ?: continue
                settings[key] = clean
            }
            val budgets = legacyMain.optJSONObject("budgets") ?: JSONObject()
            val budgetKeys = budgets.keys()
            while (budgetKeys.hasNext()) {
                val month = budgetKeys.next()
                val value = budgets.opt(month)
                if (value == null || value == JSONObject.NULL) continue
                val clean = LocalStoreValidation.sanitizeSetting("budget_$month", value.toString()) ?: continue
                settings["budget_$month"] = clean
            }
        }

        if (legacyTracker != null) {
            val items = legacyTracker.optJSONArray("items") ?: JSONArray()
            for (i in 0 until items.length()) {
                val tracker = preparedEntity(items.optJSONObject(i) ?: continue)
                val history = tracker.optJSONObject("entries") ?: JSONObject()
                val historyKeys = history.keys()
                while (historyKeys.hasNext()) {
                    val date = historyKeys.next()
                    val entry = history.optJSONObject(date) ?: continue
                    val value = LocalStoreValidation.readFiniteNumber(entry, "value") ?: continue
                    if (!InputValidation.isValidDate(date) || tracker.optString("id").isBlank()) continue
                    entries += LocalStore.Entry(
                        tracker.optString("id"), date, value,
                        entry.optString("status"), entry.optString("notes")
                    )
                }
                tracker.remove("entries")
                val clean = LocalStoreValidation.sanitizeEntity("tracker", tracker) ?: continue
                entities.getOrPut("tracker") { mutableListOf() }.add(clean)
            }
            val tasks = legacyTracker.optJSONArray("tasks") ?: JSONArray()
            for (i in 0 until tasks.length()) {
                val task = preparedEntity(tasks.optJSONObject(i) ?: continue)
                val clean = LocalStoreValidation.sanitizeEntity("task", task) ?: continue
                entities.getOrPut("task") { mutableListOf() }.add(clean)
            }
        }
        return PreparedBundle(PreparedData(entities.mapValues { it.value.toList() }, entries, settings), media)
    }

    private fun prepareNativeData(root: JSONObject): PreparedData {
        require(root.optString("format") == BackupArchive.DATA_FORMAT) { "Unsupported backup data format" }
        require(root.optInt("version", 1) == 1) { "Unsupported backup data version" }
        val groups = root.optJSONObject("entities") ?: throw IllegalArgumentException("Missing records")
        val entities = linkedMapOf<String, List<JSONObject>>()
        for (type in LocalStore.TYPES) {
            val rows = groups.optJSONArray(type) ?: JSONArray()
            val cleanRows = mutableListOf<JSONObject>()
            for (i in 0 until rows.length()) {
                val source = rows.optJSONObject(i) ?: continue
                LocalStoreValidation.sanitizeEntity(type, preparedEntity(source))?.let(cleanRows::add)
            }
            entities[type] = cleanRows
        }
        val entries = mutableListOf<LocalStore.Entry>()
        val logs = root.optJSONArray("entries") ?: JSONArray()
        for (i in 0 until logs.length()) {
            val source = logs.optJSONObject(i) ?: continue
            val owner = source.optString("ownerId").trim()
            val date = source.optString("date").trim()
            val value = LocalStoreValidation.readFiniteNumber(source, "value") ?: continue
            if (LocalStoreValidation.isValidEntry(owner, date, value)) {
                entries += LocalStore.Entry(owner, date, value, source.optString("status"), source.optString("notes"))
            }
        }
        val settings = linkedMapOf<String, String>()
        val sourceSettings = root.optJSONObject("settings") ?: JSONObject()
        val keys = sourceSettings.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (key in AiSettings.BACKUP_EXCLUDED_KEYS) continue
            val value = sourceSettings.opt(key)
            if (value == null || value == JSONObject.NULL) continue
            LocalStoreValidation.sanitizeSetting(key, value.toString())?.let { settings[key] = it }
        }
        return PreparedData(entities, entries, settings)
    }

    /** Sanitize a payload read one bounded record at a time from data.json. */
    private fun prepareNativePayload(payload: NativeBackupReader.Payload): PreparedData {
        require(payload.format == BackupArchive.DATA_FORMAT) { "Unsupported backup data format" }
        require(payload.version == 1) { "Unsupported backup data version" }

        val entities = linkedMapOf<String, List<JSONObject>>()
        for (type in LocalStore.TYPES) {
            val cleanRows = mutableListOf<JSONObject>()
            for (source in payload.entities[type].orEmpty()) {
                LocalStoreValidation.sanitizeEntity(type, preparedEntity(source))?.let(cleanRows::add)
            }
            entities[type] = cleanRows
        }

        val entries = mutableListOf<LocalStore.Entry>()
        for (source in payload.entries) {
            if (LocalStoreValidation.isValidEntry(source.ownerId, source.date, source.value)) {
                entries += LocalStore.Entry(source.ownerId, source.date, source.value, source.status, source.notes)
            }
        }

        val settings = linkedMapOf<String, String>()
        for ((key, value) in payload.settings) {
            if (key in AiSettings.BACKUP_EXCLUDED_KEYS) continue
            LocalStoreValidation.sanitizeSetting(key, value)?.let { settings[key] = it }
        }
        return PreparedData(entities, entries, settings)
    }

    private fun validateArchiveMedia(prepared: PreparedData, archivePhotos: Set<String>) {
        val references = preparedPhotoReferences(prepared)
        for (name in references) {
            require(name in archivePhotos) { "Backup is missing referenced photo: $name" }
        }
        require(archivePhotos.containsAll(references)) { "Backup photo list is incomplete" }
        // A v1 archive is self-contained.  Rejecting unreferenced members also
        // prevents an accidental temporary camera file from being restored.
        require(archivePhotos.none { it !in references }) {
            "Backup contains an unreferenced photo"
        }
    }

    private fun removeMissingPhotoReferences(prepared: PreparedData, available: Set<String>) {
        for (records in prepared.entities.values) {
            for (record in records) {
                for (field in LocalStoreValidation.PHOTO_FIELDS) {
                    val name = record.optString(field)
                    if (name.isNotBlank() && name !in available) record.remove(field)
                }
            }
        }
    }

    private fun applyPreparedData(prepared: PreparedData, mediaFiles: Map<String, File>) {
        synchronized(LocalStore.MEDIA_LOCK) {
            val promoted = promoteMedia(mediaFiles)
            var committed = false
            try {
                rewritePhotoReferences(prepared, promoted)
                val db = store.writableDatabase
                db.beginTransaction()
                try {
                    db.delete("entities", null, null)
                    db.delete("entries", null, null)
                    db.delete("settings", null, null)
                    for (type in LocalStore.TYPES) {
                        prepared.entities[type].orEmpty().forEach { store.writeEntity(db, type, it) }
                    }
                    prepared.entries.forEach {
                        store.writeEntry(db, it.ownerId, it.date, it.value, it.status, it.notes)
                    }
                    prepared.settings.forEach { (key, value) -> store.writeSetting(db, key, value) }
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
                committed = true
                store.cleanupOrphanedPhotos()
                store.bumpRevision()
            } catch (t: Throwable) {
                // Never delete promoted media after the database transaction has
                // committed: the committed records would point to missing files.
                if (!committed) promoted.values.forEach { name -> File(store.photoDirectory, name).delete() }
                throw t
            }
        }
    }

    /**
     * Copies staged photos to the live media directory before the DB commit.
     * Existing files are never overwritten; a collision gets a fresh name and
     * the entity references are rewritten accordingly.  If the transaction
     * fails, the newly copied files are removed and the old media remains.
     */
    private fun promoteMedia(mediaFiles: Map<String, File>): Map<String, String> {
        val result = linkedMapOf<String, String>()
        val created = mutableListOf<File>()
        try {
            for ((name, source) in mediaFiles) {
                if (!BackupArchive.isSafePhotoName(name)) continue
                if (!source.isFile || source.length() > BackupArchive.MAX_PHOTO_BYTES) {
                    throw IllegalArgumentException("Invalid photo in backup: $name")
                }
                var targetName = name
                var target = File(store.photoDirectory, targetName)
                if (target.exists()) {
                    // Keep the collision name within the archive's 180-character
                    // limit; otherwise the next export would reject the restored
                    // photo as unsafe and silently drop its reference.
                    val extension = name.substringAfterLast('.', "jpg")
                    val stem = name.substringBeforeLast('.', "photo")
                    val prefix = "import_${UUID.randomUUID()}_"
                    val maxStem = (BackupArchive.MAX_PHOTO_NAME_CHARS - prefix.length - extension.length - 1)
                        .coerceAtLeast(1)
                    do {
                        targetName = "$prefix${stem.take(maxStem)}.$extension"
                        target = File(store.photoDirectory, targetName)
                    } while (target.exists())
                }
                val temporary = File(store.photoDirectory, ".$targetName.${UUID.randomUUID()}.tmp")
                try {
                    source.inputStream().use { input ->
                        temporary.outputStream().use { output ->
                            input.copyTo(output)
                            output.fd.sync()
                        }
                    }
                    // The temporary and final files are in the same directory, so the
                    // rename is atomic. A failed rename must abort the import rather
                    // than expose a partially copied photo.
                    if (!temporary.renameTo(target)) {
                        throw IOException("Could not atomically install imported photo: $name")
                    }
                } finally {
                    temporary.delete()
                }
                created += target
                result[name] = targetName
            }
            return result
        } catch (t: Throwable) {
            created.forEach { it.delete() }
            throw t
        }
    }

    private fun rewritePhotoReferences(prepared: PreparedData, mapping: Map<String, String>) {
        for (records in prepared.entities.values) {
            for (record in records) {
                for (field in LocalStoreValidation.PHOTO_FIELDS) {
                    val old = record.optString(field)
                    mapping[old]?.let { record.put(field, it) }
                }
            }
        }
    }

    private fun collectReferencedPhotos(): List<BackupArchive.PhotoSource> {
        val result = linkedMapOf<String, BackupArchive.PhotoSource>()
        val includePhysique = includePhysiquePhotos()
        for (type in LocalStoreValidation.MEDIA_TYPES) {
            if (!shouldExportEntityType(type, includePhysique)) continue
            store.queryEntities(type) { source ->
                val clean = LocalStoreValidation.sanitizeEntity(type, source) ?: return@queryEntities
                removeMissingPhotoReferencesInRecord(clean)
                for (field in LocalStoreValidation.PHOTO_FIELDS) {
                    val name = clean.optString(field).trim()
                    if (name.isBlank()) continue
                    val file = store.photoFile(name) ?: continue
                    if (!file.isFile) continue
                    if (file.length() > BackupArchive.MAX_PHOTO_BYTES) {
                        throw IllegalArgumentException("Photo too large: $name")
                    }
                    if (!result.containsKey(name)) result[name] = BackupArchive.PhotoSource(name, file)
                }
            }
        }
        return result.values.toList()
    }

    internal fun referencedPhotoNames(): Set<String> {
        val result = linkedSetOf<String>()
        for (type in LocalStoreValidation.MEDIA_TYPES) {
            store.queryEntities(type) { source ->
                val clean = LocalStoreValidation.sanitizeEntity(type, source) ?: return@queryEntities
                for (field in LocalStoreValidation.PHOTO_FIELDS) {
                    val name = clean.optString(field).trim()
                    if (name.isNotBlank()) result += name
                }
            }
        }
        return result
    }

    private fun preparedPhotoReferences(prepared: PreparedData): Set<String> {
        val result = linkedSetOf<String>()
        for ((type, records) in prepared.entities) {
            if (type !in LocalStoreValidation.MEDIA_TYPES) continue
            for (record in records) {
                for (field in LocalStoreValidation.PHOTO_FIELDS) {
                    val name = record.optString(field).trim()
                    if (name.isNotBlank()) result += name
                }
            }
        }
        return result
    }

    private fun removeMissingPhotoReferencesInRecord(record: JSONObject) {
        for (field in LocalStoreValidation.PHOTO_FIELDS) {
            val name = record.optString(field).trim()
            if (name.isNotBlank() && (store.photoFile(name)?.isFile != true)) record.remove(field)
        }
    }

    /** Writes data.json incrementally; photos are never represented in JSON. */
    private fun writeDataSnapshot(target: File) {
        target.outputStream().bufferedWriter(Charsets.UTF_8).use { out ->
            out.write("{\n")
            out.write("  \"format\": ${JSONObject.quote(BackupArchive.DATA_FORMAT)},\n")
            out.write("  \"version\": 1,\n")
            out.write("  \"exportedAt\": ${System.currentTimeMillis()},\n")
            out.write("  \"entities\": {\n")
            val includePhysique = includePhysiquePhotos()
            for ((typeIndex, type) in LocalStore.TYPES.withIndex()) {
                out.write("    ${JSONObject.quote(type)}: [\n")
                var first = true
                if (shouldExportEntityType(type, includePhysique)) {
                    store.queryEntities(type) { source ->
                        val clean = LocalStoreValidation.sanitizeEntity(type, source) ?: return@queryEntities
                        if (type in LocalStoreValidation.MEDIA_TYPES) removeMissingPhotoReferencesInRecord(clean)
                        try {
                            if (!first) out.write(",\n")
                            out.write("      " + prettyJson(clean, "      "))
                            first = false
                        } catch (_: Exception) { }
                    }
                }
                out.write("\n    ]")
                if (typeIndex < LocalStore.TYPES.lastIndex) out.write(",")
                out.write("\n")
            }
            out.write("  },\n")
            out.write("  \"entries\": [\n")
            var firstEntry = true
            store.readableDatabase.query(
                "entries",
                arrayOf("owner_id", "date", "value", "status", "notes"),
                null, null, null, null, "date DESC"
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    val owner = cursor.getString(0)
                    val date = cursor.getString(1)
                    val value = cursor.getDouble(2)
                    if (!LocalStoreValidation.isValidEntry(owner, date, value)) continue
                    if (!firstEntry) out.write(",\n")
                    out.write("      " + prettyJson(JSONObject().apply {
                        put("ownerId", owner); put("date", date); put("value", value)
                        put("status", cursor.getString(3)); put("notes", cursor.getString(4))
                    }, "      "))
                    firstEntry = false
                }
            }
            out.write("\n  ],\n")
            out.write("  \"settings\": {\n")
            var firstSetting = true
            store.readableDatabase.query("settings", arrayOf("key", "value"), null, null, null, null, null).use { cursor ->
                while (cursor.moveToNext()) {
                    val key = cursor.getString(0)
                    if (key in AiSettings.BACKUP_EXCLUDED_KEYS) continue
                    val value = LocalStoreValidation.sanitizeSetting(key, cursor.getString(1)) ?: continue
                    if (!firstSetting) out.write(",\n")
                    out.write("    ${JSONObject.quote(key)}: ${JSONObject.quote(value)}")
                    firstSetting = false
                }
            }
            out.write("\n  }\n}\n")
        }
    }

    private fun prettyJson(value: JSONObject, indent: String): String =
        value.toString(2).replace("\n", "\n$indent")

    private fun extractLegacyPhoto(item: JSONObject, media: MutableMap<String, ByteArray>) {
        val photo = item.optString("photo")
        if (!photo.startsWith("data:image/") || !photo.contains("base64,")) return
        val bytes = decodeBase64(photo.substringAfter("base64,")) ?: return
        if (bytes.size > BackupArchive.MAX_PHOTO_BYTES) {
            item.remove("photo")
            return
        }
        val name = "import_${LocalStore.freshId()}.png"
        media[name] = bytes
        item.put("photo", name)
    }

    private fun decodeBase64(value: String): ByteArray? = try {
        Base64.getMimeDecoder().decode(value)
    } catch (_: Exception) {
        null
    }
}

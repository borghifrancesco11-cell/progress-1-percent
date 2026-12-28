package com.progressone.nativeapp.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

/**
 * Native, versioned SQLite data store. No WebView, no JavaScript bridge, no localStorage.
 * Media is stored in internal app files rather than in the database or in a base64 UI state.
 * Core entities are independent rows; history is separately indexed by (item, calendar date).
 *
 * Every write goes through the same small validation policy as an import.  A
 * malformed row is ignored rather than being allowed to poison calculations
 * with NaN, infinity, or an impossible calendar date.
 */
class LocalStore(private val appContext: Context) : SQLiteOpenHelper(appContext, "progress_one.db", null, 3) {
    var revision by mutableIntStateOf(0)
        private set
    val photoDirectory: File = File(appContext.filesDir, "garments").apply { mkdirs() }
    internal val cacheDirectory: File get() = appContext.cacheDir
    private val backup = LocalStoreBackup(this)

    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE entities (
            type TEXT NOT NULL,
            id TEXT NOT NULL,
            payload TEXT NOT NULL,
            created_at INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            PRIMARY KEY(type,id)
        )""")
        db.execSQL("CREATE INDEX ix_entities_type_updated ON entities(type,updated_at)")
        db.execSQL("""CREATE TABLE entries (
            owner_id TEXT NOT NULL,
            date TEXT NOT NULL,
            value REAL NOT NULL DEFAULT 0,
            status TEXT NOT NULL DEFAULT '',
            notes TEXT NOT NULL DEFAULT '',
            PRIMARY KEY(owner_id,date)
        )""")
        db.execSQL("CREATE INDEX ix_entries_date ON entries(date)")
        db.execSQL("CREATE TABLE settings (key TEXT PRIMARY KEY, value TEXT NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Never DROP user data on version changes.
        if (oldVersion < 2) {
            db.execSQL("CREATE INDEX IF NOT EXISTS ix_entries_date ON entries(date)")
        }
        if (oldVersion < 3) {
            LocalStoreValidation.cleanInvalidHistoricalData(db)
        }
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        // Older databases may contain values written before finite-number and
        // strict-date validation existed.  Clean those rows on open while
        // preserving every valid user record.
        LocalStoreValidation.cleanInvalidHistoricalData(db)
    }

    fun all(type: String): List<JSONObject> {
        if (type !in TYPES) return emptyList()
        val result = mutableListOf<JSONObject>()
        readableDatabase.query("entities", arrayOf("payload"), "type=?", arrayOf(type), null, null,
            "updated_at DESC").use { cursor ->
            while (cursor.moveToNext()) {
                try {
                    val source = JSONObject(cursor.getString(0))
                    LocalStoreValidation.sanitizeEntity(type, source)?.let(result::add)
                } catch (_: Exception) { /* corrupt row isolated */ }
            }
        }
        return result
    }

    fun find(type: String, id: String): JSONObject? = all(type).firstOrNull { it.optString("id") == id }

    /**
     * Stores a valid record.  Invalid optional fields are removed; records
     * whose central field is malformed (for example a transaction amount or a
     * sleep date) are skipped.  This keeps UI callers from persisting a
     * partially corrupt object while still allowing ordinary edits.
     */
    fun put(type: String, record: JSONObject): Boolean {
        require(type in TYPES) { "Unsupported record type" }
        synchronized(MEDIA_LOCK) {
            try {
                val id = record.optString("id").trim().ifBlank { freshId() }
                record.put("id", id)
                val clean = LocalStoreValidation.sanitizeEntity(type, record) ?: return false
                writeEntity(writableDatabase, type, clean)
                revision++
                return true
            } catch (_: Exception) {
                // A malformed caller object must not make the rest of the app
                // crash or write NaN into SQLite.
                return false
            }
        }
    }

    internal fun writeEntity(db: SQLiteDatabase, type: String, record: JSONObject) {
        val now = System.currentTimeMillis()
        val row = ContentValues().apply {
            put("type", type)
            put("id", record.getString("id"))
            put("payload", record.toString())
            put("created_at", now)
            put("updated_at", now)
        }
        db.insertWithOnConflict("entities", null, row, SQLiteDatabase.CONFLICT_REPLACE)
    }

    internal fun writeSetting(db: SQLiteDatabase, key: String, value: String) {
        db.insertWithOnConflict("settings", null, ContentValues().apply {
            put("key", key); put("value", value)
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    internal fun writeEntry(
        db: SQLiteDatabase,
        id: String,
        date: String,
        value: Double,
        status: String,
        notes: String
    ) {
        if (!LocalStoreValidation.isValidEntry(id, date, value)) return
        db.insertWithOnConflict("entries", null, ContentValues().apply {
            put("owner_id", id); put("date", date); put("value", value)
            put("status", status); put("notes", notes)
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }

    internal fun queryEntities(type: String, block: (JSONObject) -> Unit) {
        readableDatabase.query("entities", arrayOf("payload"), "type=?", arrayOf(type), null, null,
            "updated_at DESC").use { cursor ->
            while (cursor.moveToNext()) {
                // Only malformed persisted JSON is isolated.  Exceptions raised
                // by the callback (for example an oversized referenced photo)
                // must abort the export instead of producing an incomplete ZIP.
                val source = try {
                    JSONObject(cursor.getString(0))
                } catch (_: Exception) {
                    continue
                }
                block(source)
            }
        }
    }

    internal fun bumpRevision() {
        revision++
    }

    fun remove(type: String, id: String) {
        synchronized(MEDIA_LOCK) {
            // Defer media deletion until the record is gone, and keep shared imported files.
            val oldRecord = if (type in MEDIA_TYPES) find(type, id) else null
            val pendingPhoto = oldRecord?.optString("photo")
            val pendingOriginal = oldRecord?.optString("sourcePhoto")
            if (type == "garment") {
                all("outfit").forEach { outfit ->
                    val updated = JSONArray()
                    val items = outfit.optJSONArray("items") ?: JSONArray()
                    for (i in 0 until items.length()) if (items.optString(i) != id) updated.put(items.optString(i))
                    outfit.put("items", updated)
                    writeEntity(writableDatabase, "outfit", outfit)
                }
            }
            writableDatabase.delete("entities", "type=? AND id=?", arrayOf(type, id))
            writableDatabase.delete("entries", "owner_id=?", arrayOf(id))
            cleanupUnreferencedPhoto(pendingPhoto)
            cleanupUnreferencedPhoto(pendingOriginal)
            revision++
        }
    }

    fun saveEntry(id: String, date: String, value: Double, status: String = "done", note: String = "") {
        if (!LocalStoreValidation.isValidEntry(id, date, value)) return
        synchronized(MEDIA_LOCK) {
            val row = ContentValues().apply {
                put("owner_id", id); put("date", date); put("value", value)
                put("status", status); put("notes", note)
            }
            writableDatabase.insertWithOnConflict("entries", null, row, SQLiteDatabase.CONFLICT_REPLACE)
            revision++
        }
    }

    fun deleteEntry(id: String, date: String) {
        if (id.isBlank() || !InputValidation.isValidDate(date)) return
        synchronized(MEDIA_LOCK) {
            writableDatabase.delete("entries", "owner_id=? AND date=?", arrayOf(id, date))
            revision++
        }
    }

    data class Entry(val ownerId: String, val date: String, val value: Double, val status: String, val notes: String)

    fun entries(id: String? = null): List<Entry> {
        val result = mutableListOf<Entry>()
        readableDatabase.query("entries", arrayOf("owner_id", "date", "value", "status", "notes"),
            if (id == null) null else "owner_id=?", if (id == null) null else arrayOf(id),
            null, null, "date DESC").use { cursor ->
            while (cursor.moveToNext()) {
                val owner = cursor.getString(0)
                val date = cursor.getString(1)
                val value = cursor.getDouble(2)
                if (LocalStoreValidation.isValidEntry(owner, date, value)) {
                    result += Entry(owner, date, value, cursor.getString(3), cursor.getString(4))
                }
            }
        }
        return result
    }

    fun setting(key: String, default: String = ""): String {
        readableDatabase.query("settings", arrayOf("value"), "key=?", arrayOf(key),
            null, null, null).use { if (it.moveToFirst()) {
            val value = LocalStoreValidation.sanitizeSetting(key, it.getString(0))
            if (value != null) return value
        } }
        return default
    }

    fun setSetting(key: String, value: String) {
        val clean = LocalStoreValidation.sanitizeSetting(key, value) ?: return
        synchronized(MEDIA_LOCK) {
            val c = ContentValues().apply { put("key", key); put("value", clean) }
            writableDatabase.insertWithOnConflict("settings", null, c, SQLiteDatabase.CONFLICT_REPLACE)
            revision++
        }
    }

    /**
     * Runs a media-file mutation under the same process-wide lock used by
     * backup snapshots.  Callers must only use this for short, non-blocking
     * filesystem operations; record updates use [put] directly.
     */
    fun <T> withMediaLock(action: () -> T): T = synchronized(MEDIA_LOCK) { action() }

    fun photoFile(filename: String): File? {
        if (filename.isBlank() || filename != File(filename).name ||
            filename.contains('\u0000') ||
            !(filename.endsWith(".png") || filename.endsWith(".jpg"))) return null
        return File(photoDirectory, filename)
    }

    /** Remove a media file only if no persisted media-capable record still uses it. */
    fun cleanupUnreferencedPhoto(filename: String?) {
        if (filename.isNullOrBlank()) return
        synchronized(MEDIA_LOCK) {
            if (MEDIA_TYPES.flatMap { all(it) }.none {
                    it.optString("photo") == filename || it.optString("sourcePhoto") == filename
                }) {
                photoFile(filename)?.delete()
            }
        }
    }

    /** Remove all media which is not referenced by a persisted garment/food record. */
    internal fun cleanupOrphanedPhotos() {
        synchronized(MEDIA_LOCK) {
            val referenced = backup.referencedPhotoNames()
            photoDirectory.listFiles()?.forEach { file ->
                if (file.isFile && file.name !in referenced) file.delete()
            }
        }
    }

    /**
     * Exports the current data as a streaming ZIP archive.  Only photos which
     * are actually referenced by persisted garment/food records are included;
     * orphaned camera files and temporary files are intentionally ignored.
     */
    fun exportArchive(output: OutputStream) = backup.exportArchive(output)

    /** Alias with a name convenient for callers that treat it as a backup. */
    fun exportBackup(output: OutputStream) = exportArchive(output)

    /**
     * Imports a ZIP archive.  The archive is fully validated and its photos
     * are staged before the SQLite transaction starts.  The transaction and
     * media promotion are rolled back on failure, leaving the old user data
     * and old photos intact.
     */
    fun importArchive(input: InputStream): String = backup.importArchive(input)

    /** Alias with a name convenient for callers that treat it as a backup. */
    fun importBackup(input: InputStream): String = importArchive(input)

    /**
     * Detects a ZIP archive or a legacy JSON document without buffering the
     * complete input.  Legacy JSON remains supported for migration purposes.
     */
    fun importBackupOrLegacy(input: InputStream): String = backup.importBackupOrLegacy(input)

    /**
     * Legacy JSON import.  The 60 MB character limit applies only to this
     * legacy text format; the v1 ZIP archive has its own byte limits.
     */
    fun importJson(source: String): String = backup.importJson(source)

    /**
     * Kept for source compatibility with older integrations.  New exports use
     * [exportArchive], which is binary, readable and does not Base64-encode
     * photos.  This legacy view intentionally contains records and settings,
     * but not an unbounded photo payload.
     */
    @Deprecated("Use exportArchive(OutputStream) for the v1 ZIP format")
    fun exportJson(): String = backup.exportJson()

    companion object {
        /** Process-wide lock: multiple LocalStore instances share the same database and media directory. */
        internal val MEDIA_LOCK = Any()

        val TYPES = listOf("tracker", "task", "challenge", "garment", "outfit", "wear",
            "subject", "grade", "exam", "transaction", "packing", "wishlist",
            "journal", "plan", "focus_session", "food",
            "sleep", "gym_template", "gym_workout", "pdf_book", "biometric",
            "physique_photo", "workout_plan", "lookmax_item", "lookmax_photo")
        fun freshId(): String = UUID.randomUUID().toString()
        fun obj(vararg parts: Pair<String, Any?>): JSONObject = JSONObject().apply {
            for ((k, v) in parts) put(k, v)
            if (optString("id").isBlank()) put("id", freshId())
        }

        internal val MEDIA_TYPES: Set<String> get() = LocalStoreValidation.MEDIA_TYPES
    }
}

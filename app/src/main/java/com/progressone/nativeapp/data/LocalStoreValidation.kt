package com.progressone.nativeapp.data

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

internal object LocalStoreValidation {
    val PHOTO_FIELDS = setOf("photo", "sourcePhoto")
    val MEDIA_TYPES = setOf("garment", "food", "gym_workout", "physique_photo", "lookmax_photo")
    val DATE_FIELDS = setOf(
        "date", "due", "created", "deadline", "startDate",
        "endDate", "plannedDate", "added", "completedAt"
    )
    val NUMERIC_FIELDS = setOf(
        "value", "target", "step", "amount", "price",
        "weight", "height", "minutes", "quality", "goal", "duration", "reps", "rest",
        "kcal", "protein", "carbs", "fat", "foodScore", "portionGrams", "per100kcal",
        "per100protein", "per100carbs", "per100fat", "limit"
    )
    val FOOD_NUMERIC_FIELDS = setOf(
        "kcal", "protein", "carbs", "fat", "portionGrams",
        "per100kcal", "per100protein", "per100carbs", "per100fat"
    )
    val NEGATIVE_ALLOWED_FIELDS = setOf<String>()
    val REQUIRED_TEXT_FIELDS = mapOf(
        "tracker" to listOf("name"),
        "task" to listOf("name"),
        "garment" to listOf("name"),
        "subject" to listOf("name"),
        "exam" to listOf("title"),
        "transaction" to listOf("title", "type"),
        "food" to listOf("name"),
        "gym_workout" to listOf("name"),
        "pdf_book" to listOf("title"),
        "biometric" to listOf("kind"),
        "physique_photo" to listOf("angle"),
        "workout_plan" to listOf("name"),
        "lookmax_item" to listOf("title"),
        "lookmax_photo" to listOf("angle"),
    )
    val REQUIRED_DATE_TYPES = mapOf(
        "transaction" to listOf("date"),
        "sleep" to listOf("date"),
        "food" to listOf("date"),
        "wear" to listOf("date"),
        "journal" to listOf("date"),
        "exam" to listOf("date"),
        "gym_workout" to listOf("date"),
        "biometric" to listOf("date"),
        "physique_photo" to listOf("date"),
        "lookmax_photo" to listOf("date"),
    )

    /** Removes malformed historical rows and non-finite values in-place. */
    fun cleanInvalidHistoricalData(db: SQLiteDatabase) {
        val badEntities = mutableListOf<Pair<String, String>>()
        val changedEntities = mutableListOf<Triple<String, String, String>>()
        db.query("entities", arrayOf("type", "id", "payload"), null, null, null, null, null).use { cursor ->
            while (cursor.moveToNext()) {
                val type = cursor.getString(0)
                val id = cursor.getString(1)
                val payload = cursor.getString(2)
                if (type !in LocalStore.TYPES || id.isBlank()) {
                    badEntities += type to id
                    continue
                }
                val clean = try { sanitizeEntity(type, JSONObject(payload)) } catch (_: Exception) { null }
                if (clean == null) badEntities += type to id
                else if (clean.toString() != payload) changedEntities += Triple(type, id, clean.toString())
            }
        }
        badEntities.forEach { (type, id) -> db.delete("entities", "type=? AND id=?", arrayOf(type, id)) }
        changedEntities.forEach { (type, id, payload) ->
            db.update(
                "entities",
                ContentValues().apply { put("payload", payload) },
                "type=? AND id=?",
                arrayOf(type, id)
            )
        }

        val badEntries = mutableListOf<Pair<String, String>>()
        db.query("entries", arrayOf("owner_id", "date", "value"), null, null, null, null, null).use { cursor ->
            while (cursor.moveToNext()) {
                val owner = cursor.getString(0)
                val date = cursor.getString(1)
                val value = cursor.getDouble(2)
                if (!isValidEntry(owner, date, value)) badEntries += owner to date
            }
        }
        badEntries.forEach { (owner, date) ->
            db.delete("entries", "owner_id=? AND date=?", arrayOf(owner, date))
        }

        val badSettings = mutableListOf<String>()
        db.query("settings", arrayOf("key", "value"), null, null, null, null, null).use { cursor ->
            while (cursor.moveToNext()) {
                val key = cursor.getString(0)
                val value = cursor.getString(1)
                if (sanitizeSetting(key, value) == null) badSettings += key
            }
        }
        badSettings.forEach { db.delete("settings", "key=?", arrayOf(it)) }
    }

    fun sanitizeSetting(key: String, value: String): String? {
        return when {
            key == "user_weight_kg" -> if (value.isBlank()) "" else
                InputValidation.parseWeightKg(value)?.toString()
            key == "user_height_cm" -> if (value.isBlank()) "" else
                InputValidation.parseHeightCm(value)?.toString()
            key == "user_age" -> if (value.isBlank()) "" else
                InputValidation.parseAgeYears(value)?.toString()
            key == "user_name" -> value.trim().takeIf { it.length <= 80 }
            key == "city" -> value.trim().takeIf { it.length <= 120 }
            key == "latitude" -> if (value.isBlank()) "" else value.trim().toDoubleOrNull()
                ?.takeIf { it.isFinite() && it in -90.0..90.0 }?.toString()
            key == "longitude" -> if (value.isBlank()) "" else value.trim().toDoubleOrNull()
                ?.takeIf { it.isFinite() && it in -180.0..180.0 }?.toString()
            key == "sleep_target_hours" -> if (value.isBlank()) null else
                InputValidation.parseNonNegativeNumber(value)?.coerceIn(4.0, 12.0)?.toString()
            key == "food_target_kcal" -> if (value.isBlank()) null else
                InputValidation.parseNonNegativeNumber(value)
                    ?.takeIf { it in 1.0..100_000.0 }?.toString()
            key == "food_target_protein" || key == "food_target_carbs" || key == "food_target_fat" ->
                if (value.isBlank()) null else InputValidation.parseNonNegativeNumber(value)
                    ?.takeIf { it in 1.0..10_000.0 }?.toString()
            key == "app_language" -> value.trim().lowercase(Locale.ROOT)
                .takeIf { it in setOf("system", "en", "it") }
            key == "auto_backup_enabled" -> value.trim().lowercase(Locale.ROOT)
                .takeIf { it in setOf("true", "false") }
            key == "auto_backup_interval_days" -> value.trim()
                .takeIf { it in setOf("1", "7") }
            key == "auto_backup_keep_count" -> value.trim().toIntOrNull()
                ?.takeIf { it in 1..20 }?.toString()
            key == "ai_enabled" -> value.trim().lowercase(Locale.ROOT)
                .takeIf { it in setOf("true", "false") }
            key == "ai_timeout_sec" -> value.trim().toIntOrNull()
                ?.takeIf { it in 5..120 }?.toString()
            key == "ai_endpoint" -> value.trim().takeIf { it.length <= 300 }
            key == "ai_model" -> value.trim().takeIf { it.length <= 120 }
            key == "ai_api_key" -> value.takeIf { it.length <= 512 }
            key == "hc_auto_sync_enabled" -> value.trim().lowercase(Locale.ROOT)
                .takeIf { it in setOf("true", "false") }
            key == "backup_include_physique_photos" -> value.trim().lowercase(Locale.ROOT)
                .takeIf { it in setOf("true", "false") }
            key == "physique_consent_accepted" -> value.trim().lowercase(Locale.ROOT)
                .takeIf { it in setOf("true", "false") }
            key == "backup_include_lookmax_photos" -> value.trim().lowercase(Locale.ROOT)
                .takeIf { it in setOf("true", "false") }
            key == "lookmax_consent_accepted" -> value.trim().lowercase(Locale.ROOT)
                .takeIf { it in setOf("true", "false") }
            key.startsWith("budget_") -> if (value.isBlank()) null else
                InputValidation.parseAmount(value)?.toString()
            else -> value
        }
    }

    /**
     * Returns a sanitized copy of an entity, or null when its central fields
     * are unusable.  Optional malformed fields are removed; central fields
     * cause the record to be skipped.
     */
    fun sanitizeEntity(type: String, source: JSONObject): JSONObject? {
        val obj = try { JSONObject(source.toString()) } catch (_: Exception) { return null }
        val id = obj.optString("id").trim()
        if (id.isBlank() || id.length > 240) return null

        // Core records are not useful when their identifying text is missing. Reject
        // incomplete imports instead of persisting blank tasks, meals or transactions.
        for (field in REQUIRED_TEXT_FIELDS[type].orEmpty()) {
            val text = obj.optString(field).trim()
            if (text.isBlank() || text.length > 500) return null
            obj.put(field, text)
        }

        // Photo references are local filenames, never paths or URLs, and are
        // meaningful only for the two media-backed record types.
        if (type in MEDIA_TYPES) {
            for (field in PHOTO_FIELDS) {
                val name = obj.optString(field).trim()
                if (name.isNotBlank() && !BackupArchive.isSafePhotoName(name)) obj.remove(field)
            }
        } else {
            PHOTO_FIELDS.forEach(obj::remove)
        }

        when (type) {
            "transaction" -> {
                val date = obj.optString("date").trim()
                if (!InputValidation.isValidDate(date)) return null
                val amount = readFiniteNumber(obj, "amount") ?: return null
                if (amount !in InputValidation.MIN_MONEY_AMOUNT..InputValidation.MAX_MONEY_AMOUNT) return null
                obj.put("amount", amount)
                val transactionType = obj.optString("type").trim()
                if (transactionType !in setOf("income", "expense")) return null
            }
            "sleep" -> {
                val date = obj.optString("date").trim()
                if (!InputValidation.isValidDate(date)) return null
                if (!InputValidation.isValidTime(obj.optString("bed")) ||
                    !InputValidation.isValidTime(obj.optString("wake"))) return null
                val minutes = readFiniteNumber(obj, "minutes") ?: return null
                if (minutes !in 0.0..1440.0) return null
                obj.put("minutes", minutes)
                val quality = readFiniteNumber(obj, "quality") ?: return null
                if (quality !in 0.0..5.0) return null
                obj.put("quality", quality)
            }
            "food" -> {
                val date = obj.optString("date").trim()
                if (!InputValidation.isValidDate(date)) return null
                for (field in FOOD_NUMERIC_FIELDS) {
                    if (!obj.has(field) || obj.isNull(field)) continue
                    val number = readFiniteNumber(obj, field) ?: return null
                    if (number < 0.0 || number > 100_000.0) return null
                    obj.put(field, number)
                }
                val score = readFiniteNumber(obj, "foodScore")
                if (score != null) {
                    if (score !in 0.0..100.0) return null
                    obj.put("foodScore", score)
                }
                if (obj.optBoolean("nutritionKnown")) {
                    for (field in listOf("kcal", "protein", "carbs", "fat")) {
                        val total = readFiniteNumber(obj, field) ?: return null
                        if (total !in 0.0..100_000.0) return null
                        obj.put(field, total)
                    }
                }
            }
            "task" -> {
                val due = obj.optString("due").trim()
                if (due.isNotBlank() && !InputValidation.isValidDate(due)) return null
                if (due.isBlank()) obj.remove("due")
                val reminder = obj.optString("reminder").trim()
                if (reminder.isNotBlank()) {
                    if (!InputValidation.isValidTime(reminder)) return null
                }
                val history = obj.optJSONArray("completedHistory")
                if (history != null) {
                    val cleanHistory = JSONArray()
                    for (i in 0 until history.length()) {
                        val date = history.optString(i).trim()
                        if (InputValidation.isValidDate(date)) cleanHistory.put(date)
                    }
                    obj.put("completedHistory", cleanHistory)
                }
                val completedAt = obj.optString("completedAt").trim()
                if (completedAt.isNotBlank() && !InputValidation.isValidDate(completedAt)) obj.remove("completedAt")
            }
            "grade" -> {
                val value = readFiniteNumber(obj, "value") ?: return null
                if (value !in 0.0..10.0) return null
                obj.put("value", value)
                val weight = readFiniteNumber(obj, "weight")
                if (weight != null) {
                    if (weight < 0.0 || weight > 1_000.0) return null
                    obj.put("weight", weight)
                }
            }
            "gym_workout" -> {
                if (!validateWorkoutSets(obj)) return null
            }
            "biometric" -> {
                val kind = obj.optString("kind").trim()
                if (kind !in HealthConnectMapper.BIOMETRIC_KINDS) return null
                val value = readFiniteNumber(obj, "value") ?: return null
                if (value !in 0.0..100_000.0) return null
                obj.put("value", value)
            }
            "physique_photo" -> {
                val angle = obj.optString("angle").trim().lowercase(Locale.ROOT)
                if (angle !in setOf("front", "side", "back")) return null
                obj.put("angle", angle)
            }
            "workout_plan" -> {
                if (WorkoutPlanValidator.fromJson(obj) == null) return null
            }
            "lookmax_item" -> {
                val period = obj.optString("period").trim().lowercase(Locale.ROOT)
                if (period !in LookmaxDefaults.ALLOWED_PERIODS) return null
                obj.put("period", period)
                val category = obj.optString("category").trim().lowercase(Locale.ROOT)
                if (category !in LookmaxDefaults.ALLOWED_CATEGORIES) return null
                obj.put("category", category)
                if (obj.has("sortOrder") && !obj.isNull("sortOrder")) {
                    val sort = readFiniteNumber(obj, "sortOrder") ?: return null
                    if (sort !in 0.0..10_000.0) return null
                    obj.put("sortOrder", sort.toInt())
                } else {
                    obj.put("sortOrder", 0)
                }
            }
            "lookmax_photo" -> {
                val angle = obj.optString("angle").trim().lowercase(Locale.ROOT)
                if (angle !in LookmaxDefaults.ALLOWED_PHOTO_ANGLES) return null
                obj.put("angle", angle)
            }
        }

        // Dates in all other record kinds are optional, but if present they
        // must be real ISO dates in the supported year window.
        for (field in DATE_FIELDS) {
            if (!obj.has(field) || obj.isNull(field)) continue
            val value = obj.optString(field).trim()
            if (value.isBlank()) {
                obj.remove(field)
            } else if (!InputValidation.isValidDate(value)) {
                return null
            } else {
                obj.put(field, value)
            }
        }
        for (field in REQUIRED_DATE_TYPES[type].orEmpty()) {
            if (!InputValidation.isValidDate(obj.optString(field))) return null
        }

        // Generic numeric fields must never retain NaN/infinity.  A malformed
        // value invalidates the record rather than being silently changed to
        // zero, which would look like real user data.
        for (field in NUMERIC_FIELDS) {
            if (!obj.has(field) || obj.isNull(field)) continue
            val number = readFiniteNumber(obj, field) ?: return null
            if (number < 0.0 && field !in NEGATIVE_ALLOWED_FIELDS) return null
            obj.put(field, number)
        }
        return obj
    }

    fun validateWorkoutSets(record: JSONObject): Boolean {
        if (!validateSetArray(record.optJSONArray("sets"))) return false
        val exercises = record.optJSONArray("exercises") ?: return true
        if (exercises.length() > 10_000) return false
        for (index in 0 until exercises.length()) {
            val exercise = exercises.optJSONObject(index) ?: return false
            if (!validateSetArray(exercise.optJSONArray("sets"))) return false
        }
        return true
    }

    fun validateSetArray(sets: JSONArray?): Boolean {
        if (sets == null) return true
        if (sets.length() > 100_000) return false
        for (index in 0 until sets.length()) {
            val set = sets.optJSONObject(index) ?: return false
            val weight = readFiniteNumber(set, "weight") ?: return false
            val reps = readFiniteNumber(set, "reps") ?: return false
            if (weight !in 0.0..100_000.0 || reps !in 0.0..100_000.0) return false
        }
        return true
    }

    fun readFiniteNumber(obj: JSONObject, key: String): Double? {
        if (!obj.has(key) || obj.isNull(key)) return null
        val raw = obj.opt(key) ?: return null
        val value = when (raw) {
            is Number -> raw.toDouble()
            is String -> raw.trim().replace(',', '.').toDoubleOrNull()
            else -> null
        }
        return value?.takeIf { it.isFinite() }
    }

    fun isValidEntry(id: String, date: String, value: Double): Boolean =
        id.isNotBlank() && InputValidation.isValidDate(date) && value.isFinite()
}

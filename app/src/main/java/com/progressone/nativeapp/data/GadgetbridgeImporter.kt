package com.progressone.nativeapp.data

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import android.provider.DocumentsContract
import com.progressone.nativeapp.widget.ProgressWidgetProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.zip.ZipInputStream
import kotlin.math.ceil
import kotlin.math.roundToInt

enum class GbSleepStage { LIGHT, DEEP, REM }

data class GbRawSample(
    val timestampSec: Long,
    val steps: Int,
    val heartRate: Int,
    val rawKind: Int,
)

data class GbRawWorkout(
    val id: Long,
    val name: String,
    val startEpochSec: Long,
    val endEpochSec: Long,
    val activityKind: Int,
    val summaryJson: String? = null,
    val calories: Double? = null,
    val distanceMeters: Double? = null,
    val deviceName: String = "",
)

data class GbSummaryMetrics(
    val calories: Double? = null,
    val distanceMeters: Double? = null,
    val steps: Long? = null,
    val avgHr: Double? = null,
)

data class GbSleepSession(
    val startInstant: Instant,
    val endInstant: Instant,
    val deepMinutes: Int,
    val remMinutes: Int,
    val quality: Int,
)

data class GbDayMetrics(
    val date: String,
    val steps: Long,
    val restingHrBpm: Double?,
)

data class GadgetbridgeImportResult(
    val deviceName: String = "",
    val sleepImported: Int = 0,
    val workoutsImported: Int = 0,
    val biometricsImported: Int = 0,
    val todaySteps: Long = 0L,
    val latestRhrBpm: Double? = null,
    val skippedDuplicates: Int = 0,
)

/** Pure JVM mapping, clustering, and deduplication logic for Gadgetbridge SQLite exports. */
object GadgetbridgeMapper {
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

    fun normalizeEpochSeconds(raw: Long): Long {
        if (raw <= 0L) return 0L
        return if (raw >= 10_000_000_000L) raw / 1000L else raw
    }

    fun parseSummaryMetrics(summaryJson: String?): GbSummaryMetrics {
        if (summaryJson.isNullOrBlank()) return GbSummaryMetrics()
        val json = runCatching { JSONObject(summaryJson) }.getOrNull() ?: return GbSummaryMetrics()
        fun extractNum(vararg keys: String): Double? {
            for (k in keys) {
                if (!json.has(k)) continue
                val raw = json.opt(k) ?: continue
                val num = when (raw) {
                    is Number -> raw.toDouble()
                    is JSONObject -> raw.optDouble("value", Double.NaN)
                    is String -> raw.toDoubleOrNull() ?: Double.NaN
                    else -> Double.NaN
                }
                if (num.isFinite() && num > 0.0) return num
            }
            return null
        }
        return GbSummaryMetrics(
            calories = extractNum("calories", "activeCalories", "kcal", "burnedCalories"),
            distanceMeters = extractNum("distanceMeters", "distance", "totalDistanceMeters"),
            steps = extractNum("steps", "totalSteps", "stepCount")?.toLong(),
            avgHr = extractNum("averageHR", "avgHr", "heartRateAvg", "averageHeartRate"),
        )
    }

    fun formatActivityKind(kind: Int, fallbackName: String): String {
        val mapped = when (kind) {
            16 -> "Walking"
            32, 33 -> "Running"
            48 -> "Cycling"
            64 -> "Swimming"
            80 -> "Strength"
            16_777_216, 17, 18 -> "Hiking"
            34 -> "Treadmill"
            65, 66 -> "Swimming"
            96, 97 -> "Rowing"
            112 -> "Yoga"
            128 -> "HIIT"
            else -> ""
        }
        return fallbackName.trim().takeIf { it.isNotBlank() } ?: mapped.ifBlank { "Workout" }
    }

    fun isSleepSample(rawKind: Int, huamiStyle: Boolean): GbSleepStage? = if (huamiStyle) {
        when (rawKind) {
            112, 121, 122 -> GbSleepStage.LIGHT
            123, 124 -> GbSleepStage.DEEP
            125 -> GbSleepStage.REM
            else -> null
        }
    } else {
        when (rawKind) {
            2 -> GbSleepStage.LIGHT
            4 -> GbSleepStage.DEEP
            5 -> GbSleepStage.REM
            else -> null
        }
    }

    fun extractSleepSessions(
        samples: List<GbRawSample>,
        huamiStyle: Boolean,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): List<GbSleepSession> {
        val sleepPoints = samples
            .mapNotNull { s ->
                val sec = normalizeEpochSeconds(s.timestampSec)
                val stage = isSleepSample(s.rawKind, huamiStyle)
                if (sec > 0L && stage != null) sec to stage else null
            }
            .sortedBy { it.first }

        if (sleepPoints.isEmpty()) return emptyList()

        val maxGapSec = 25L * 60L
        val sessions = mutableListOf<GbSleepSession>()
        var clusterStart = sleepPoints.first().first
        var clusterEnd = clusterStart
        var deepCount = if (sleepPoints.first().second == GbSleepStage.DEEP) 1 else 0
        var remCount = if (sleepPoints.first().second == GbSleepStage.REM) 1 else 0
        var totalCount = 1

        fun flush() {
            val endSec = clusterEnd + 60L
            val minutes = ((endSec - clusterStart) / 60L).toInt()
            if (minutes in 90..960) {
                val deepRatio = if (totalCount > 0) deepCount.toDouble() / totalCount else 0.0
                val remRatio = if (totalCount > 0) remCount.toDouble() / totalCount else 0.0
                val restorativeRatio = deepRatio + remRatio
                val quality = when {
                    minutes >= 420 && restorativeRatio >= 0.30 -> 5
                    minutes >= 360 && restorativeRatio >= 0.18 -> 4
                    minutes >= 300 -> 3
                    minutes >= 210 -> 2
                    else -> 1
                }
                sessions += GbSleepSession(
                    startInstant = Instant.ofEpochSecond(clusterStart),
                    endInstant = Instant.ofEpochSecond(endSec),
                    deepMinutes = ((minutes * deepRatio).roundToInt()).coerceAtLeast(0),
                    remMinutes = ((minutes * remRatio).roundToInt()).coerceAtLeast(0),
                    quality = quality,
                )
            }
        }

        for (i in 1 until sleepPoints.size) {
            val (sec, stage) = sleepPoints[i]
            if (sec - clusterEnd <= maxGapSec) {
                clusterEnd = sec
                totalCount++
                if (stage == GbSleepStage.DEEP) deepCount++
                if (stage == GbSleepStage.REM) remCount++
            } else {
                flush()
                clusterStart = sec
                clusterEnd = sec
                deepCount = if (stage == GbSleepStage.DEEP) 1 else 0
                remCount = if (stage == GbSleepStage.REM) 1 else 0
                totalCount = 1
            }
        }
        flush()
        return sessions.filter { it.endInstant.atZone(zoneId).toLocalDate() != null }
    }

    fun computeDailyStepsAndRhr(
        samples: List<GbRawSample>,
        huamiStyle: Boolean,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Map<String, GbDayMetrics> {
        val stepsByDate = linkedMapOf<String, Long>()
        val sleepHrByDate = linkedMapOf<String, MutableList<Int>>()
        val allHrByDate = linkedMapOf<String, MutableList<Int>>()

        for (s in samples) {
            val sec = normalizeEpochSeconds(s.timestampSec)
            if (sec <= 0L) continue
            val date = Instant.ofEpochSecond(sec).atZone(zoneId).toLocalDate().toString()
            if (s.steps > 0) {
                stepsByDate[date] = (stepsByDate[date] ?: 0L) + s.steps.toLong()
            } else if (!stepsByDate.containsKey(date)) {
                stepsByDate[date] = 0L
            }
            if (s.heartRate in 30..210) {
                allHrByDate.getOrPut(date) { mutableListOf() }.add(s.heartRate)
                if (isSleepSample(s.rawKind, huamiStyle) != null) {
                    sleepHrByDate.getOrPut(date) { mutableListOf() }.add(s.heartRate)
                }
            }
        }

        val allDates = (stepsByDate.keys + allHrByDate.keys).toSortedSet()
        return allDates.associateWith { date ->
            val sleepHrs = sleepHrByDate[date].orEmpty().sorted()
            val allHrs = allHrByDate[date].orEmpty().sorted()
            val rhr = when {
                sleepHrs.size >= 5 -> sleepHrs[percentileIndex(sleepHrs.size, 0.25)].toDouble()
                allHrs.size >= 5 -> allHrs[percentileIndex(allHrs.size, 0.15)].toDouble()
                else -> null
            }
            GbDayMetrics(
                date = date,
                steps = stepsByDate[date] ?: 0L,
                restingHrBpm = rhr,
            )
        }
    }

    private fun percentileIndex(size: Int, fraction: Double): Int =
        (ceil(size * fraction).toInt() - 1).coerceIn(0, (size - 1).coerceAtLeast(0))

    fun mapSleep(
        session: GbSleepSession,
        deviceName: String,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): JSONObject? {
        if (!session.endInstant.isAfter(session.startInstant)) return null
        val minutes = Duration.between(session.startInstant, session.endInstant).toMinutes().toInt()
        if (minutes !in 15..1440) return null
        val startLocal = session.startInstant.atZone(zoneId)
        val endLocal = session.endInstant.atZone(zoneId)
        val gbId = "gb_sleep_${session.startInstant.epochSecond}_${session.endInstant.epochSecond}"
        val noteParts = mutableListOf<String>()
        if (session.deepMinutes > 0) noteParts += "Deep ${session.deepMinutes}m"
        if (session.remMinutes > 0) noteParts += "REM ${session.remMinutes}m"
        noteParts += if (deviceName.isNotBlank()) "Gadgetbridge · $deviceName" else "Gadgetbridge"
        return LocalStore.obj(
            "id" to gbId.take(120),
            "hcId" to gbId.take(120),
            "source" to "gadgetbridge",
            "watchDevice" to deviceName.trim().take(60),
            "date" to endLocal.toLocalDate().toString(),
            "bed" to timeFmt.format(startLocal.toLocalTime()),
            "wake" to timeFmt.format(endLocal.toLocalTime()),
            "minutes" to minutes,
            "quality" to session.quality.coerceIn(1, 5),
            "note" to noteParts.joinToString(" · "),
        )
    }

    fun mapWorkout(
        raw: GbRawWorkout,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): JSONObject? {
        val startSec = normalizeEpochSeconds(raw.startEpochSec)
        val endSec = normalizeEpochSeconds(raw.endEpochSec)
        if (startSec <= 0L || endSec <= startSec) return null
        val startInstant = Instant.ofEpochSecond(startSec)
        val endInstant = Instant.ofEpochSecond(endSec)
        val minutes = Duration.between(startInstant, endInstant).toMinutes().toInt().coerceIn(1, 600)
        val metrics = parseSummaryMetrics(raw.summaryJson)
        val kcal = raw.calories?.takeIf { it.isFinite() && it > 0.0 } ?: metrics.calories
        val distMeters = raw.distanceMeters?.takeIf { it.isFinite() && it > 0.0 } ?: metrics.distanceMeters
        val distKm = distMeters?.let { it / 1000.0 }?.takeIf { it.isFinite() && it > 0.0 }
        val exType = formatActivityKind(raw.activityKind, "")
        val title = formatActivityKind(raw.activityKind, raw.name)
        val gbId = "gb_gym_${raw.id}_${startSec}"
        val startLocal = startInstant.atZone(zoneId)
        val noteParts = mutableListOf<String>()
        if (distKm != null && distKm >= 0.05) noteParts += String.format(Locale.US, "%.2f km", distKm)
        if (kcal != null && kcal >= 1.0) noteParts += "${kcal.roundToInt()} kcal"
        noteParts += if (raw.deviceName.isNotBlank()) "Gadgetbridge · ${raw.deviceName}" else "Gadgetbridge"

        val obj = LocalStore.obj(
            "id" to gbId.take(120),
            "hcId" to gbId.take(120),
            "source" to "gadgetbridge",
            "watchDevice" to raw.deviceName.trim().take(60),
            "name" to title.take(120),
            "date" to startLocal.toLocalDate().toString(),
            "startTime" to timeFmt.format(startLocal.toLocalTime()),
            "startMs" to startInstant.toEpochMilli(),
            "endMs" to endInstant.toEpochMilli(),
            "duration" to minutes,
            "notes" to noteParts.joinToString(" · "),
            "exerciseType" to exType,
            "exercises" to JSONArray(),
        )
        if (distKm != null) obj.put("distanceKm", (distKm * 100.0).roundToInt() / 100.0)
        if (kcal != null) obj.put("activeKcal", kcal.roundToInt().toDouble())
        return obj
    }

    fun mapBiometric(
        date: String,
        kind: String,
        value: Double,
        unit: String,
        deviceName: String,
    ): JSONObject? {
        if (date.isBlank() || kind !in HealthConnectMapper.BIOMETRIC_KINDS || !value.isFinite() || value <= 0.0) {
            return null
        }
        val rounded = (value * 10.0).roundToInt() / 10.0
        val gbId = "gb_bio_${kind}_$date"
        return LocalStore.obj(
            "id" to gbId,
            "hcId" to gbId,
            "source" to "gadgetbridge",
            "watchDevice" to deviceName.trim().take(60),
            "date" to date,
            "kind" to kind,
            "value" to rounded,
            "unit" to unit.take(24),
        )
    }
}

/** Offline Gadgetbridge SQLite / ZIP importer with optional SAF folder auto-sync via JobScheduler. */
object GadgetbridgeImporter {
    const val JOB_ID = 4109
    private const val SYNC_INTERVAL_MS = 6L * 60L * 60L * 1000L
    private const val MAX_IMPORT_BYTES = 128L * 1024L * 1024L
    private val SQLITE_MAGIC = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)
    private val SYNC_LOCK = Any()
    private val TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US)

    fun importFromUri(
        context: Context,
        store: LocalStore,
        uri: Uri,
        days: Long = 30L,
    ): Result<GadgetbridgeImportResult> = synchronized(SYNC_LOCK) {
        val tempFiles = mutableListOf<File>()
        try {
            val rawTemp = File.createTempFile("gb_in_", ".tmp", context.cacheDir).also { tempFiles += it }
            val input = context.contentResolver.openInputStream(uri)
                ?: return Result.failure(IllegalArgumentException("Cannot open selected file."))
            input.use { stream -> copyLimited(stream, rawTemp, MAX_IMPORT_BYTES) }

            val dbFile = when {
                hasMagic(rawTemp, SQLITE_MAGIC) -> rawTemp
                isZipFile(rawTemp) -> extractSqliteFromZip(rawTemp, context.cacheDir)
                    ?.also { tempFiles += it }
                    ?: return Result.failure(IllegalArgumentException("No Gadgetbridge SQLite database found in ZIP."))
                else -> return Result.failure(IllegalArgumentException("File is not a Gadgetbridge database (.db or .zip)."))
            }
            val res = importFromSqliteFile(dbFile, store, days = days)
            if (res.isSuccess) {
                store.setSetting("gb_last_error", "")
                ProgressWidgetProvider.refreshAll(context)
            } else {
                store.setSetting("gb_last_error", res.exceptionOrNull()?.message.orEmpty())
            }
            res
        } catch (e: Exception) {
            store.setSetting("gb_last_error", e.message.orEmpty())
            Result.failure(e)
        } finally {
            tempFiles.forEach { runCatching { it.delete() } }
        }
    }

    fun importFromSqliteFile(
        dbFile: File,
        store: LocalStore,
        days: Long = 30L,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Result<GadgetbridgeImportResult> = runCatching {
        val db = SQLiteDatabase.openDatabase(dbFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
        db.use { sqlite ->
            val tables = mutableSetOf<String>()
            sqlite.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null).use { c ->
                while (c.moveToNext()) tables += c.getString(0)
            }
            val safeIdent = Regex("^[A-Za-z0-9_]+$")
            fun tableColumns(name: String): Map<String, String> {
                if (!safeIdent.matches(name)) return emptyMap()
                val cols = mutableMapOf<String, String>()
                sqlite.rawQuery("PRAGMA table_info($name)", null).use { c ->
                    val nameIdx = c.getColumnIndex("name")
                    while (c.moveToNext()) {
                        val col = if (nameIdx >= 0) c.getString(nameIdx) else c.getString(1)
                        if (!col.isNullOrBlank()) cols[col.uppercase(Locale.US)] = col
                    }
                }
                return cols
            }

            val deviceNames = mutableMapOf<Long, String>()
            if ("DEVICE" in tables) {
                val cols = tableColumns("DEVICE")
                val idCol = cols["_ID"] ?: cols["ID"]
                val aliasCol = cols["ALIAS"]
                val nameCol = cols["NAME"]
                val modelCol = cols["MODEL"]
                if (idCol != null) {
                    val projection = listOfNotNull(idCol, aliasCol, nameCol, modelCol).distinct().toTypedArray()
                    runCatching {
                        sqlite.query("DEVICE", projection, null, null, null, null, null).use { c ->
                            while (c.moveToNext()) {
                                val id = c.getLong(c.getColumnIndexOrThrow(idCol))
                                val label = listOfNotNull(aliasCol, nameCol, modelCol)
                                    .firstNotNullOfOrNull { colName ->
                                        val idx = c.getColumnIndex(colName)
                                        if (idx >= 0 && !c.isNull(idx)) c.getString(idx)?.trim()?.takeIf { it.isNotBlank() } else null
                                    }.orEmpty()
                                if (label.isNotBlank()) deviceNames[id] = label
                            }
                        }
                    }
                }
            }
            val primaryDevice = deviceNames.values.firstOrNull().orEmpty()

            val today = LocalDate.now(zoneId)
            val todayIso = today.toString()
            val cutoffEpochSec = today.minusDays(days).atStartOfDay(zoneId).toEpochSecond()
            val cutoffEpochMs = cutoffEpochSec * 1000L

            val existingSleeps = store.all("sleep").toMutableList()
            val existingWorkouts = store.all("gym_workout").toMutableList()
            var sleepImported = 0
            var workoutsImported = 0
            var biometricsImported = 0
            var skippedDuplicates = 0

            // 1. Read workouts from BASE_ACTIVITY_SUMMARY
            if ("BASE_ACTIVITY_SUMMARY" in tables) {
                val cols = tableColumns("BASE_ACTIVITY_SUMMARY")
                val idCol = cols["_ID"] ?: cols["ID"]
                val nameCol = cols["NAME"]
                val startCol = cols["START_TIME"] ?: cols["TIMESTAMP"]
                val endCol = cols["END_TIME"]
                val durCol = cols["DURATION"]
                val kindCol = cols["ACTIVITY_KIND"]
                val summaryCol = cols["SUMMARY_DATA"]
                val kcalCol = cols["CALORIES"]
                val distCol = cols["DISTANCE"]
                val devCol = cols["DEVICE_ID"]

                if (startCol != null && (endCol != null || durCol != null)) {
                    val proj = listOfNotNull(idCol, nameCol, startCol, endCol, durCol, kindCol, summaryCol, kcalCol, distCol, devCol).distinct().toTypedArray()
                    val sel = "$startCol >= ? OR $startCol >= ?"
                    runCatching {
                        sqlite.query("BASE_ACTIVITY_SUMMARY", proj, sel, arrayOf(cutoffEpochSec.toString(), cutoffEpochMs.toString()), null, null, "$startCol DESC").use { c ->
                            while (c.moveToNext()) {
                                val rawStart = c.getLong(c.getColumnIndexOrThrow(startCol))
                                val startSec = GadgetbridgeMapper.normalizeEpochSeconds(rawStart)
                                if (startSec < cutoffEpochSec) continue
                                val endSec = when {
                                    endCol != null && !c.isNull(c.getColumnIndexOrThrow(endCol)) ->
                                        GadgetbridgeMapper.normalizeEpochSeconds(c.getLong(c.getColumnIndexOrThrow(endCol)))
                                    durCol != null && !c.isNull(c.getColumnIndexOrThrow(durCol)) ->
                                        startSec + c.getLong(c.getColumnIndexOrThrow(durCol)).coerceAtLeast(0L)
                                    else -> startSec
                                }
                                if (endSec <= startSec) continue
                                val rowId = idCol?.let { c.getLong(c.getColumnIndexOrThrow(it)) } ?: startSec
                                val name = nameCol?.let { idx -> c.getColumnIndex(idx).takeIf { it >= 0 && !c.isNull(it) }?.let { c.getString(it) } }.orEmpty()
                                val kind = kindCol?.let { idx -> c.getColumnIndex(idx).takeIf { it >= 0 && !c.isNull(it) }?.let { c.getInt(it) } } ?: 0
                                val summaryJson = summaryCol?.let { idx -> c.getColumnIndex(idx).takeIf { it >= 0 && !c.isNull(it) }?.let { c.getString(it) } }
                                val kcal = kcalCol?.let { idx -> c.getColumnIndex(idx).takeIf { it >= 0 && !c.isNull(it) }?.let { c.getDouble(it) } }
                                val dist = distCol?.let { idx -> c.getColumnIndex(idx).takeIf { it >= 0 && !c.isNull(it) }?.let { c.getDouble(it) } }
                                val devId = devCol?.let { idx -> c.getColumnIndex(idx).takeIf { it >= 0 && !c.isNull(it) }?.let { c.getLong(it) } }
                                val devName = devId?.let { deviceNames[it] } ?: primaryDevice

                                val raw = GbRawWorkout(rowId, name, startSec, endSec, kind, summaryJson, kcal, dist, devName)
                                val mapped = GadgetbridgeMapper.mapWorkout(raw, zoneId) ?: continue
                                val hcId = mapped.optString("hcId")
                                val date = mapped.optString("date")
                                if (HealthConnectMapper.hasOverlappingEntry(
                                        existing = existingWorkouts,
                                        hcId = hcId,
                                        date = date,
                                        startInstant = Instant.ofEpochSecond(startSec),
                                        endInstant = Instant.ofEpochSecond(endSec),
                                        zoneId = zoneId,
                                        isSleep = false,
                                    )
                                ) {
                                    skippedDuplicates++
                                    continue
                                }
                                if (store.put("gym_workout", mapped)) {
                                    existingWorkouts.add(mapped)
                                    workoutsImported++
                                }
                            }
                        }
                    }
                }
            }

            // 2. Read all *_ACTIVITY_SAMPLE tables dynamically
            val sampleTables = tables.filter { it.uppercase(Locale.US).endsWith("_ACTIVITY_SAMPLE") }
            var bestTodaySteps = 0L
            var latestRhrBpm: Double? = null
            var latestRhrDate = ""

            for (tableName in sampleTables) {
                if (!safeIdent.matches(tableName)) continue
                val cols = tableColumns(tableName)
                val tsCol = cols["TIMESTAMP"] ?: continue
                val stepsCol = cols["STEPS"]
                val hrCol = cols["HEART_RATE"] ?: cols["HR"]
                val kindCol = cols["RAW_KIND"] ?: cols["ACTIVITY_KIND"]
                val devCol = cols["DEVICE_ID"]
                val huamiStyle = tableName.uppercase(Locale.US).let {
                    it.contains("MI_BAND") || it.contains("HUAMI") || it.contains("AMAZFIT")
                }

                val proj = listOfNotNull(tsCol, stepsCol, hrCol, kindCol, devCol).distinct().toTypedArray()
                val samplesByDevice = linkedMapOf<Long, MutableList<GbRawSample>>()
                val sel = "$tsCol >= ?"
                runCatching {
                    sqlite.query(tableName, proj, sel, arrayOf(cutoffEpochSec.toString()), null, null, "$tsCol ASC").use { c ->
                        val tsIdx = c.getColumnIndexOrThrow(tsCol)
                        val stepsIdx = stepsCol?.let { c.getColumnIndex(it) } ?: -1
                        val hrIdx = hrCol?.let { c.getColumnIndex(it) } ?: -1
                        val kindIdx = kindCol?.let { c.getColumnIndex(it) } ?: -1
                        val devIdx = devCol?.let { c.getColumnIndex(it) } ?: -1
                        while (c.moveToNext()) {
                            val sec = GadgetbridgeMapper.normalizeEpochSeconds(c.getLong(tsIdx))
                            if (sec < cutoffEpochSec) continue
                            val steps = if (stepsIdx >= 0 && !c.isNull(stepsIdx)) c.getInt(stepsIdx) else 0
                            val hr = if (hrIdx >= 0 && !c.isNull(hrIdx)) c.getInt(hrIdx) else 0
                            val kind = if (kindIdx >= 0 && !c.isNull(kindIdx)) c.getInt(kindIdx) else 0
                            val devId = if (devIdx >= 0 && !c.isNull(devIdx)) c.getLong(devIdx) else 0L
                            samplesByDevice.getOrPut(devId) { mutableListOf() }.add(GbRawSample(sec, steps, hr, kind))
                        }
                    }
                }.onFailure { e ->
                    android.util.Log.w("GadgetbridgeImporter", "Failed reading $tableName: ${e.message}")
                }

                for ((devId, samples) in samplesByDevice) {
                    if (samples.isEmpty()) continue
                    val devName = deviceNames[devId] ?: primaryDevice
                    val sleepSessions = GadgetbridgeMapper.extractSleepSessions(samples, huamiStyle, zoneId)
                    for (session in sleepSessions) {
                        val mapped = GadgetbridgeMapper.mapSleep(session, devName, zoneId) ?: continue
                        if (HealthConnectMapper.hasOverlappingEntry(
                                existing = existingSleeps,
                                hcId = mapped.optString("hcId"),
                                date = mapped.optString("date"),
                                startInstant = session.startInstant,
                                endInstant = session.endInstant,
                                zoneId = zoneId,
                                isSleep = true,
                            )
                        ) {
                            skippedDuplicates++
                            continue
                        }
                        if (store.put("sleep", mapped)) {
                            existingSleeps.add(mapped)
                            sleepImported++
                        }
                    }
                    val dayMetrics = GadgetbridgeMapper.computeDailyStepsAndRhr(samples, huamiStyle, zoneId)
                    val todaySteps = dayMetrics[todayIso]?.steps ?: 0L
                    if (todaySteps > bestTodaySteps) bestTodaySteps = todaySteps
                    for ((date, metrics) in dayMetrics) {
                        val rhr = metrics.restingHrBpm ?: continue
                        val mappedBio = GadgetbridgeMapper.mapBiometric(date, "rhr", rhr, "bpm", devName) ?: continue
                        if (store.put("biometric", mappedBio)) biometricsImported++
                        if (date >= latestRhrDate) {
                            latestRhrDate = date
                            latestRhrBpm = rhr
                        }
                    }
                }
            }

            val timestamp = LocalDateTime.now(zoneId).format(TS_FMT)
            store.setSetting("gb_last_sync", timestamp)
            if (primaryDevice.isNotBlank()) store.setSetting("gb_device_name", primaryDevice)
            store.setSetting("gb_today_steps", bestTodaySteps.toString())
            val prevSteps = store.setting("hc_today_steps", "0").toLongOrNull() ?: 0L
            if (bestTodaySteps > prevSteps) store.setSetting("hc_today_steps", bestTodaySteps.toString())
            latestRhrBpm?.let { store.setSetting("hc_latest_rhr", it.roundToInt().toString()) }

            GadgetbridgeImportResult(
                deviceName = primaryDevice,
                sleepImported = sleepImported,
                workoutsImported = workoutsImported,
                biometricsImported = biometricsImported,
                todaySteps = bestTodaySteps,
                latestRhrBpm = latestRhrBpm,
                skippedDuplicates = skippedDuplicates,
            )
        }
    }

    fun hasValidReadTreePermission(context: Context, treeUriString: String): Boolean {
        if (treeUriString.isBlank()) return false
        val target = runCatching { Uri.parse(treeUriString) }.getOrNull() ?: return false
        return runCatching {
            context.contentResolver.persistedUriPermissions.any { perm ->
                perm.uri == target && perm.isReadPermission
            }
        }.getOrDefault(false)
    }

    fun syncFromFolder(
        context: Context,
        store: LocalStore,
        force: Boolean = false,
    ): Result<GadgetbridgeImportResult> {
        val treeUriString = store.setting("gb_tree_uri", "")
        if (treeUriString.isBlank() || !hasValidReadTreePermission(context, treeUriString)) {
            val msg = "Gadgetbridge folder permission was revoked. Please pick the folder again."
            store.setSetting("gb_last_error", msg)
            return Result.failure(IllegalStateException(msg))
        }
        val cr = context.contentResolver
        val treeUri = Uri.parse(treeUriString)
        val treeDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrElse {
            store.setSetting("gb_last_error", it.message.orEmpty())
            return Result.failure(it)
        }
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            DocumentsContract.Document.COLUMN_SIZE,
        )
        var bestDocId: String? = null
        var bestModified = -1L
        var bestSig = ""
        runCatching {
            cr.query(childrenUri, projection, null, null, null)?.use { c ->
                while (c.moveToNext()) {
                    val docId = if (c.isNull(0)) null else c.getString(0)
                    val name = if (c.isNull(1)) null else c.getString(1)
                    val modified = if (c.isNull(2)) 0L else c.getLong(2)
                    val size = if (c.isNull(3)) 0L else c.getLong(3)
                    if (docId.isNullOrBlank() || name.isNullOrBlank()) continue
                    val lower = name.lowercase(Locale.US)
                    val matches = lower == "gadgetbridge" ||
                        lower.endsWith(".db") ||
                        lower.endsWith(".sqlite") ||
                        (lower.contains("gadgetbridge") && lower.endsWith(".zip")) ||
                        lower.endsWith(".zip")
                    if (!matches) continue
                    if (modified >= bestModified) {
                        bestModified = modified
                        bestDocId = docId
                        bestSig = "$name|$modified|$size"
                    }
                }
            }
        }
        val targetDocId = bestDocId
            ?: return Result.failure(IllegalStateException("No Gadgetbridge export found in folder."))
        if (!force && bestSig.isNotBlank() && bestSig == store.setting("gb_last_file_sig", "")) {
            return Result.success(
                GadgetbridgeImportResult(
                    deviceName = store.setting("gb_device_name", ""),
                    todaySteps = store.setting("gb_today_steps", "0").toLongOrNull() ?: 0L,
                )
            )
        }
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, targetDocId)
        val res = importFromUri(context, store, docUri)
        if (res.isSuccess && bestSig.isNotBlank()) {
            store.setSetting("gb_last_file_sig", bestSig)
        }
        return res
    }

    fun reschedule(context: Context, store: LocalStore) {
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
        val enabled = store.setting("gb_auto_sync_enabled", "false") == "true"
        val treeUri = store.setting("gb_tree_uri", "")
        if (!enabled || !hasValidReadTreePermission(context, treeUri)) {
            scheduler.cancel(JOB_ID)
            return
        }
        val component = ComponentName(context, GadgetbridgeSyncJobService::class.java)
        val existing = scheduler.getPendingJob(JOB_ID)
        if (existing != null &&
            existing.isPeriodic &&
            existing.intervalMillis == SYNC_INTERVAL_MS &&
            existing.service == component
        ) {
            return
        }
        val info = JobInfo.Builder(JOB_ID, component)
            .setPeriodic(SYNC_INTERVAL_MS)
            .setPersisted(true)
            .build()
        scheduler.schedule(info)
    }

    private fun copyLimited(input: InputStream, dest: File, maxBytes: Long) {
        var total = 0L
        val buf = ByteArray(16 * 1024)
        FileOutputStream(dest).use { out ->
            while (true) {
                val read = input.read(buf)
                if (read < 0) break
                total += read
                if (total > maxBytes) throw IllegalArgumentException("Import file exceeds 128 MB limit.")
                out.write(buf, 0, read)
            }
        }
    }

    private fun hasMagic(file: File, magic: ByteArray): Boolean {
        if (file.length() < magic.size) return false
        val header = ByteArray(magic.size)
        file.inputStream().use { if (it.read(header) != magic.size) return false }
        return header.contentEquals(magic)
    }

    private fun isZipFile(file: File): Boolean =
        hasMagic(file, byteArrayOf(0x50, 0x4B, 0x03, 0x04))

    private fun extractSqliteFromZip(zipFile: File, cacheDir: File): File? {
        ZipInputStream(BufferedInputStream(zipFile.inputStream())).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                if (entry.isDirectory || entry.name.contains("..")) {
                    zis.closeEntry()
                    continue
                }
                val candidate = File.createTempFile("gb_db_", ".db", cacheDir)
                try {
                    copyLimited(zis, candidate, MAX_IMPORT_BYTES)
                    if (hasMagic(candidate, SQLITE_MAGIC)) return candidate
                } catch (_: Exception) {
                    candidate.delete()
                }
                candidate.delete()
                zis.closeEntry()
            }
        }
        return null
    }
}

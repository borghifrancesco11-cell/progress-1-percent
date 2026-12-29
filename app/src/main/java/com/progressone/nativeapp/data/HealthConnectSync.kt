package com.progressone.nativeapp.data

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HeartRateVariabilityRmssdRecord
import androidx.health.connect.client.records.RestingHeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import org.json.JSONArray
import org.json.JSONObject
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class HealthDataType(val label: String, val permission: String) {
    SLEEP("Sleep", HealthPermission.getReadPermission(SleepSessionRecord::class)),
    STEPS("Steps", HealthPermission.getReadPermission(StepsRecord::class)),
    EXERCISE("Workouts", HealthPermission.getReadPermission(ExerciseSessionRecord::class)),
    RESTING_HR("Resting HR", HealthPermission.getReadPermission(RestingHeartRateRecord::class)),
    HRV("HRV", HealthPermission.getReadPermission(HeartRateVariabilityRmssdRecord::class)),
    ACTIVE_CALORIES("Active kcal", HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class)),
    TOTAL_CALORIES("Total kcal", HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class)),
    DISTANCE("Distance", HealthPermission.getReadPermission(DistanceRecord::class)),
}

data class HealthSyncResult(
    val sleepImported: Int = 0,
    val workoutsImported: Int = 0,
    val biometricsImported: Int = 0,
    val todaySteps: Long = 0L,
    val todayActiveKcal: Double = 0.0,
    val todayTotalKcal: Double = 0.0,
    val todayDistanceKm: Double = 0.0,
    val latestRhrBpm: Double? = null,
    val latestHrvMs: Double? = null,
)

/** Pure JVM mapping, deduplication and recovery scoring helpers for Health Connect imports. */
object HealthConnectMapper {
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
    val BIOMETRIC_KINDS = setOf("rhr", "hrv", "active_kcal", "total_kcal", "distance_km")

    fun alreadyImported(existing: List<JSONObject>, hcId: String): Boolean {
        if (hcId.isBlank()) return false
        return existing.any { it.optString("hcId") == hcId }
    }

    fun parseLocalTimeMinutes(hhmm: String): Int? {
        val parts = hhmm.trim().split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    /**
     * Prevents double counting between Health Connect records and manual entries
     * covering the same time window (within [toleranceMinutes]).
     */
    fun hasOverlappingEntry(
        existing: List<JSONObject>,
        hcId: String,
        date: String,
        startInstant: Instant,
        endInstant: Instant,
        zoneId: ZoneId = ZoneId.systemDefault(),
        toleranceMinutes: Int = 45,
        isSleep: Boolean = false,
    ): Boolean {
        if (alreadyImported(existing, hcId)) return true
        val tolSec = toleranceMinutes.coerceAtLeast(0) * 60L
        val newStart = startInstant.epochSecond
        val newEnd = endInstant.epochSecond

        for (item in existing) {
            if (item.optString("date") != date) continue
            if (isSleep) {
                val bedMin = parseLocalTimeMinutes(item.optString("bed"))
                val wakeMin = parseLocalTimeMinutes(item.optString("wake"))
                if (bedMin != null && wakeMin != null) {
                    val wakeLocal = LocalTime.of(wakeMin / 60, wakeMin % 60)
                    val bedLocal = LocalTime.of(bedMin / 60, bedMin % 60)
                    val endDate = runCatching { LocalDate.parse(date) }.getOrNull() ?: continue
                    val startDate = if (bedMin >= wakeMin) endDate.minusDays(1) else endDate
                    val exStart = startDate.atTime(bedLocal).atZone(zoneId).toEpochSecond()
                    val exEnd = endDate.atTime(wakeLocal).atZone(zoneId).toEpochSecond()
                    if (newStart <= exEnd + tolSec && newEnd >= exStart - tolSec) return true
                }
            } else {
                val exStartMs = item.optLong("startMs", 0L)
                val exEndMs = item.optLong("endMs", 0L)
                if (exStartMs > 0L && exEndMs > exStartMs) {
                    val exStart = exStartMs / 1000L
                    val exEnd = exEndMs / 1000L
                    if (newStart <= exEnd + tolSec && newEnd >= exStart - tolSec) return true
                    continue
                }
                val startTime = parseLocalTimeMinutes(item.optString("startTime"))
                val durationMin = item.optInt("duration", 0)
                if (startTime != null && durationMin > 0) {
                    val itemDate = runCatching { LocalDate.parse(date) }.getOrNull() ?: continue
                    val exStart = itemDate.atTime(startTime / 60, startTime % 60).atZone(zoneId).toEpochSecond()
                    val exEnd = exStart + durationMin * 60L
                    if (newStart <= exEnd + tolSec && newEnd >= exStart - tolSec) return true
                }
            }
        }
        return false
    }

    fun mapSleep(
        hcId: String,
        startInstant: Instant,
        endInstant: Instant,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): JSONObject? {
        if (hcId.isBlank() || !endInstant.isAfter(startInstant)) return null
        val minutes = Duration.between(startInstant, endInstant).toMinutes().toInt()
        if (minutes !in 15..1440) return null
        val startLocal = startInstant.atZone(zoneId)
        val endLocal = endInstant.atZone(zoneId)
        return LocalStore.obj(
            "id" to "hc_sleep_${hcId.take(120)}",
            "hcId" to hcId,
            "source" to "watch",
            "date" to endLocal.toLocalDate().toString(),
            "bed" to timeFmt.format(startLocal.toLocalTime()),
            "wake" to timeFmt.format(endLocal.toLocalTime()),
            "minutes" to minutes,
            "quality" to 4,
            "note" to "Health Connect"
        )
    }

    fun mapWorkout(
        hcId: String,
        title: String,
        startInstant: Instant,
        endInstant: Instant,
        zoneId: ZoneId = ZoneId.systemDefault(),
        distanceKm: Double? = null,
        activeKcal: Double? = null,
        exerciseType: String? = null,
    ): JSONObject? {
        if (hcId.isBlank() || !endInstant.isAfter(startInstant)) return null
        val minutes = Duration.between(startInstant, endInstant).toMinutes().toInt().coerceIn(1, 600)
        val startLocal = startInstant.atZone(zoneId)
        val obj = LocalStore.obj(
            "id" to "hc_gym_${hcId.take(120)}",
            "hcId" to hcId,
            "source" to "watch",
            "name" to title.trim().ifBlank { "Health Connect Workout" }.take(120),
            "date" to startLocal.toLocalDate().toString(),
            "startTime" to timeFmt.format(startLocal.toLocalTime()),
            "startMs" to startInstant.toEpochMilli(),
            "endMs" to endInstant.toEpochMilli(),
            "duration" to minutes,
            "notes" to buildWorkoutNote(distanceKm, activeKcal),
            "exercises" to JSONArray()
        )
        if (distanceKm != null && distanceKm.isFinite() && distanceKm > 0.0) {
            obj.put("distanceKm", ((distanceKm * 100.0).roundToInt() / 100.0))
        }
        if (activeKcal != null && activeKcal.isFinite() && activeKcal > 0.0) {
            obj.put("activeKcal", activeKcal.roundToInt().toDouble())
        }
        if (!exerciseType.isNullOrBlank()) {
            obj.put("exerciseType", exerciseType.trim().take(60))
        }
        return obj
    }

    private fun buildWorkoutNote(distanceKm: Double?, activeKcal: Double?): String {
        val parts = mutableListOf<String>()
        if (distanceKm != null && distanceKm.isFinite() && distanceKm >= 0.05) {
            parts += String.format(Locale.US, "%.2f km", distanceKm)
        }
        if (activeKcal != null && activeKcal.isFinite() && activeKcal >= 1.0) {
            parts += "${activeKcal.roundToInt()} kcal"
        }
        return if (parts.isEmpty()) "Imported from Health Connect"
        else parts.joinToString(" · ") + " · Health Connect"
    }

    fun mapBiometric(
        hcId: String,
        date: String,
        kind: String,
        value: Double,
        unit: String,
    ): JSONObject? {
        if (date.isBlank() || kind !in BIOMETRIC_KINDS || !value.isFinite() || value <= 0.0) return null
        val rounded = (value * 10.0).roundToInt() / 10.0
        return LocalStore.obj(
            "id" to "hc_bio_${kind}_$date",
            "hcId" to hcId.ifBlank { "agg_${kind}_$date" }.take(120),
            "source" to "watch",
            "date" to date,
            "kind" to kind,
            "value" to rounded,
            "unit" to unit.take(24),
        )
    }

    /**
     * Adjusts a sleep-based recovery score with optional resting heart rate and HRV signals.
     * Bounded to ±12 points so sleep duration/quality remain the primary driver.
     */
    fun adjustRecoveryScore(
        baseSleepScore: Int,
        rhrBpm: Double?,
        hrvMs: Double?,
    ): Int {
        if (baseSleepScore <= 0) return 0
        var delta = 0
        if (rhrBpm != null && rhrBpm.isFinite() && rhrBpm in 25.0..200.0) {
            delta += when {
                rhrBpm <= 55.0 -> 4
                rhrBpm <= 65.0 -> 0
                rhrBpm <= 75.0 -> -3
                else -> -6
            }
        }
        if (hrvMs != null && hrvMs.isFinite() && hrvMs in 1.0..300.0) {
            delta += when {
                hrvMs >= 70.0 -> 6
                hrvMs >= 45.0 -> 2
                hrvMs >= 30.0 -> -2
                else -> -6
            }
        }
        return (baseSleepScore + delta.coerceIn(-12, 12)).coerceIn(0, 100)
    }

    fun formatExerciseType(code: Int): String = when (code) {
        ExerciseSessionRecord.EXERCISE_TYPE_RUNNING,
        ExerciseSessionRecord.EXERCISE_TYPE_RUNNING_TREADMILL -> "Running"
        ExerciseSessionRecord.EXERCISE_TYPE_WALKING -> "Walking"
        ExerciseSessionRecord.EXERCISE_TYPE_BIKING,
        ExerciseSessionRecord.EXERCISE_TYPE_BIKING_STATIONARY -> "Cycling"
        ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING,
        ExerciseSessionRecord.EXERCISE_TYPE_WEIGHTLIFTING -> "Strength"
        ExerciseSessionRecord.EXERCISE_TYPE_HIGH_INTENSITY_INTERVAL_TRAINING -> "HIIT"
        ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
        ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER -> "Swimming"
        ExerciseSessionRecord.EXERCISE_TYPE_YOGA -> "Yoga"
        ExerciseSessionRecord.EXERCISE_TYPE_PILATES -> "Pilates"
        ExerciseSessionRecord.EXERCISE_TYPE_CALISTHENICS -> "Calisthenics"
        ExerciseSessionRecord.EXERCISE_TYPE_ELLIPTICAL -> "Elliptical"
        ExerciseSessionRecord.EXERCISE_TYPE_ROWING_MACHINE -> "Rowing"
        else -> "Workout"
    }
}

/** Optional Health Connect read-only sync for sleep, steps, workouts and watch biometrics. */
object HealthConnectSync {
    const val JOB_ID = 4108
    private const val SYNC_INTERVAL_MS = 6L * 60L * 60L * 1000L

    val CORE_PERMISSIONS: Set<String> = setOf(
        HealthDataType.SLEEP.permission,
        HealthDataType.STEPS.permission,
        HealthDataType.EXERCISE.permission,
    )

    val ALL_PERMISSIONS: Set<String> = HealthDataType.entries.map { it.permission }.toSet()

    val REQUIRED_PERMISSIONS: Set<String> = ALL_PERMISSIONS

    fun availabilityStatus(context: Context): Int =
        runCatching { HealthConnectClient.getSdkStatus(context) }
            .getOrDefault(HealthConnectClient.SDK_UNAVAILABLE)

    fun isAvailable(context: Context): Boolean =
        availabilityStatus(context) == HealthConnectClient.SDK_AVAILABLE

    suspend fun grantedPermissions(context: Context): Set<String> {
        if (!isAvailable(context)) return emptySet()
        return runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            client.permissionController.getGrantedPermissions()
        }.getOrDefault(emptySet())
    }

    suspend fun grantedDataTypes(context: Context): Set<HealthDataType> {
        val granted = grantedPermissions(context)
        return HealthDataType.entries.filterTo(linkedSetOf()) { it.permission in granted }
    }

    suspend fun hasAllPermissions(context: Context): Boolean {
        val granted = grantedPermissions(context)
        return granted.containsAll(CORE_PERMISSIONS)
    }

    fun isWatchEntry(entry: JSONObject): Boolean =
        entry.optString("source") in setOf("watch", "health_connect", "gadgetbridge") ||
            entry.optString("hcId").isNotBlank()

    fun watchSourceLabel(entry: JSONObject): String =
        if (entry.optString("source") == "gadgetbridge") {
            entry.optString("watchDevice").takeIf { it.isNotBlank() }?.let { "Gadgetbridge · $it" }
                ?: "Gadgetbridge"
        } else {
            "From watch"
        }

    fun reschedule(context: Context, store: LocalStore) {
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
        val enabled = store.setting("hc_auto_sync_enabled", "false") == "true"
        if (!enabled || !isAvailable(context)) {
            scheduler.cancel(JOB_ID)
            return
        }
        val component = ComponentName(context, HealthConnectSyncJobService::class.java)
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

    suspend fun syncLastDays(
        context: Context,
        store: LocalStore,
        days: Long = 14L
    ): Result<HealthSyncResult> = runCatching {
        check(isAvailable(context)) { "Health Connect is not available on this device." }
        val client = HealthConnectClient.getOrCreate(context)
        val granted = client.permissionController.getGrantedPermissions()
        check(granted.any { it in ALL_PERMISSIONS }) { "Health Connect permissions are not granted." }

        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val today = LocalDate.now(zone)
        val start = today.minusDays(days).atStartOfDay(zone).toInstant()
        val todayStart = today.atStartOfDay(zone).toInstant()
        val todayIso = today.toString()

        val existingSleeps = store.all("sleep").toMutableList()
        val existingWorkouts = store.all("gym_workout").toMutableList()
        var sleepImported = 0
        var workoutsImported = 0
        var biometricsImported = 0
        var todaySteps = store.setting("hc_today_steps", "0").toLongOrNull() ?: 0L
        var todayActiveKcal = store.setting("hc_today_active_kcal", "0").toDoubleOrNull() ?: 0.0
        var todayTotalKcal = store.setting("hc_today_total_kcal", "0").toDoubleOrNull() ?: 0.0
        var todayDistanceKm = store.setting("hc_today_distance_km", "0").toDoubleOrNull() ?: 0.0
        var latestRhrBpm: Double? = null
        var latestHrvMs: Double? = null

        val distanceRecords: List<DistanceRecord> = if (HealthDataType.DISTANCE.permission in granted) {
            runCatching {
                client.readRecords(
                    ReadRecordsRequest(DistanceRecord::class, TimeRangeFilter.between(start, now))
                ).records
            }.getOrDefault(emptyList())
        } else emptyList()

        val activeKcalRecords: List<ActiveCaloriesBurnedRecord> =
            if (HealthDataType.ACTIVE_CALORIES.permission in granted) {
                runCatching {
                    client.readRecords(
                        ReadRecordsRequest(ActiveCaloriesBurnedRecord::class, TimeRangeFilter.between(start, now))
                    ).records
                }.getOrDefault(emptyList())
            } else emptyList()

        if (HealthDataType.SLEEP.permission in granted) {
            val sleepRecords = runCatching {
                client.readRecords(
                    ReadRecordsRequest(SleepSessionRecord::class, TimeRangeFilter.between(start, now))
                ).records
            }.getOrDefault(emptyList())
            for (rec in sleepRecords) {
                val hcId = rec.metadata.id
                val endDate = rec.endTime.atZone(zone).toLocalDate().toString()
                if (HealthConnectMapper.hasOverlappingEntry(
                        existing = existingSleeps,
                        hcId = hcId,
                        date = endDate,
                        startInstant = rec.startTime,
                        endInstant = rec.endTime,
                        zoneId = zone,
                        isSleep = true,
                    )
                ) continue
                val mapped = HealthConnectMapper.mapSleep(hcId, rec.startTime, rec.endTime, zone) ?: continue
                if (store.put("sleep", mapped)) {
                    existingSleeps.add(mapped)
                    sleepImported++
                }
            }
        }

        if (HealthDataType.EXERCISE.permission in granted) {
            val exerciseRecords = runCatching {
                client.readRecords(
                    ReadRecordsRequest(ExerciseSessionRecord::class, TimeRangeFilter.between(start, now))
                ).records
            }.getOrDefault(emptyList())
            for (rec in exerciseRecords) {
                val hcId = rec.metadata.id
                val startDate = rec.startTime.atZone(zone).toLocalDate().toString()
                if (HealthConnectMapper.hasOverlappingEntry(
                        existing = existingWorkouts,
                        hcId = hcId,
                        date = startDate,
                        startInstant = rec.startTime,
                        endInstant = rec.endTime,
                        zoneId = zone,
                        isSleep = false,
                    )
                ) continue
                val distKm = distanceRecords
                    .filter { it.startTime < rec.endTime && it.endTime > rec.startTime }
                    .sumOf { it.distance.inKilometers }
                    .takeIf { it > 0.0 }
                val activeKcal = activeKcalRecords
                    .filter { it.startTime < rec.endTime && it.endTime > rec.startTime }
                    .sumOf { it.energy.inKilocalories }
                    .takeIf { it > 0.0 }
                val exType = HealthConnectMapper.formatExerciseType(rec.exerciseType)
                val title = rec.title?.takeIf { it.isNotBlank() } ?: exType
                val mapped = HealthConnectMapper.mapWorkout(
                    hcId = hcId,
                    title = title,
                    startInstant = rec.startTime,
                    endInstant = rec.endTime,
                    zoneId = zone,
                    distanceKm = distKm,
                    activeKcal = activeKcal,
                    exerciseType = exType,
                ) ?: continue
                if (store.put("gym_workout", mapped)) {
                    existingWorkouts.add(mapped)
                    workoutsImported++
                }
            }
        }

        if (HealthDataType.STEPS.permission in granted) {
            todaySteps = runCatching {
                client.readRecords(
                    ReadRecordsRequest(StepsRecord::class, TimeRangeFilter.between(todayStart, now))
                ).records.sumOf { it.count }
            }.getOrDefault(todaySteps)
        }

        if (HealthDataType.RESTING_HR.permission in granted) {
            val records = runCatching {
                client.readRecords(
                    ReadRecordsRequest(RestingHeartRateRecord::class, TimeRangeFilter.between(start, now))
                ).records
            }.getOrDefault(emptyList())
            val byDate = records.groupBy { it.time.atZone(zone).toLocalDate().toString() }
            for ((date, dayRecs) in byDate) {
                val avgBpm = dayRecs.map { it.beatsPerMinute.toDouble() }.average()
                val mapped = HealthConnectMapper.mapBiometric(
                    hcId = dayRecs.first().metadata.id,
                    date = date,
                    kind = "rhr",
                    value = avgBpm,
                    unit = "bpm",
                ) ?: continue
                if (store.put("biometric", mapped)) biometricsImported++
            }
            latestRhrBpm = byDate[todayIso]?.map { it.beatsPerMinute.toDouble() }?.average()
                ?: records.maxByOrNull { it.time }?.beatsPerMinute?.toDouble()
        }

        if (HealthDataType.HRV.permission in granted) {
            val records = runCatching {
                client.readRecords(
                    ReadRecordsRequest(HeartRateVariabilityRmssdRecord::class, TimeRangeFilter.between(start, now))
                ).records
            }.getOrDefault(emptyList())
            val byDate = records.groupBy { it.time.atZone(zone).toLocalDate().toString() }
            for ((date, dayRecs) in byDate) {
                val avgMs = dayRecs.map { it.heartRateVariabilityMillis }.average()
                val mapped = HealthConnectMapper.mapBiometric(
                    hcId = dayRecs.first().metadata.id,
                    date = date,
                    kind = "hrv",
                    value = avgMs,
                    unit = "ms",
                ) ?: continue
                if (store.put("biometric", mapped)) biometricsImported++
            }
            latestHrvMs = byDate[todayIso]?.map { it.heartRateVariabilityMillis }?.average()
                ?: records.maxByOrNull { it.time }?.heartRateVariabilityMillis
        }

        if (activeKcalRecords.isNotEmpty()) {
            val byDate = activeKcalRecords.groupBy { it.startTime.atZone(zone).toLocalDate().toString() }
            for ((date, dayRecs) in byDate) {
                val sum = dayRecs.sumOf { it.energy.inKilocalories }
                val mapped = HealthConnectMapper.mapBiometric("", date, "active_kcal", sum, "kcal") ?: continue
                if (store.put("biometric", mapped)) biometricsImported++
            }
            todayActiveKcal = byDate[todayIso]?.sumOf { it.energy.inKilocalories } ?: 0.0
        }

        if (HealthDataType.TOTAL_CALORIES.permission in granted) {
            val records = runCatching {
                client.readRecords(
                    ReadRecordsRequest(TotalCaloriesBurnedRecord::class, TimeRangeFilter.between(start, now))
                ).records
            }.getOrDefault(emptyList())
            val byDate = records.groupBy { it.startTime.atZone(zone).toLocalDate().toString() }
            for ((date, dayRecs) in byDate) {
                val sum = dayRecs.sumOf { it.energy.inKilocalories }
                val mapped = HealthConnectMapper.mapBiometric("", date, "total_kcal", sum, "kcal") ?: continue
                if (store.put("biometric", mapped)) biometricsImported++
            }
            todayTotalKcal = byDate[todayIso]?.sumOf { it.energy.inKilocalories } ?: 0.0
        }

        if (distanceRecords.isNotEmpty()) {
            val byDate = distanceRecords.groupBy { it.startTime.atZone(zone).toLocalDate().toString() }
            for ((date, dayRecs) in byDate) {
                val sum = dayRecs.sumOf { it.distance.inKilometers }
                val mapped = HealthConnectMapper.mapBiometric("", date, "distance_km", sum, "km") ?: continue
                if (store.put("biometric", mapped)) biometricsImported++
            }
            todayDistanceKm = byDate[todayIso]?.sumOf { it.distance.inKilometers } ?: 0.0
        }

        val timestamp = LocalDateTime.now(zone).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US))
        store.setSetting("hc_today_steps", todaySteps.toString())
        store.setSetting("hc_today_active_kcal", abs(todayActiveKcal).roundToInt().toString())
        store.setSetting("hc_today_total_kcal", abs(todayTotalKcal).roundToInt().toString())
        store.setSetting("hc_today_distance_km", String.format(Locale.US, "%.2f", abs(todayDistanceKm)))
        latestRhrBpm?.let { store.setSetting("hc_latest_rhr", it.roundToInt().toString()) }
        latestHrvMs?.let { store.setSetting("hc_latest_hrv", it.roundToInt().toString()) }
        store.setSetting("hc_last_sync", timestamp)
        HealthSyncResult(
            sleepImported = sleepImported,
            workoutsImported = workoutsImported,
            biometricsImported = biometricsImported,
            todaySteps = todaySteps,
            todayActiveKcal = todayActiveKcal,
            todayTotalKcal = todayTotalKcal,
            todayDistanceKm = todayDistanceKm,
            latestRhrBpm = latestRhrBpm,
            latestHrvMs = latestHrvMs,
        )
    }
}

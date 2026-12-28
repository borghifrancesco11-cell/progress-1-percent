package com.progressone.nativeapp.data

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import org.json.JSONArray
import org.json.JSONObject
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class HealthSyncResult(
    val sleepImported: Int = 0,
    val workoutsImported: Int = 0,
    val todaySteps: Long = 0L
)

/** Pure JVM mapping and deduplication helpers for Health Connect imports. */
object HealthConnectMapper {
    private val timeFmt = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

    fun alreadyImported(existing: List<JSONObject>, hcId: String): Boolean {
        if (hcId.isBlank()) return false
        return existing.any { it.optString("hcId") == hcId }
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
        zoneId: ZoneId = ZoneId.systemDefault()
    ): JSONObject? {
        if (hcId.isBlank() || !endInstant.isAfter(startInstant)) return null
        val minutes = Duration.between(startInstant, endInstant).toMinutes().toInt().coerceIn(1, 600)
        val startLocal = startInstant.atZone(zoneId)
        return LocalStore.obj(
            "id" to "hc_gym_${hcId.take(120)}",
            "hcId" to hcId,
            "name" to title.trim().ifBlank { "Health Connect Workout" }.take(120),
            "date" to startLocal.toLocalDate().toString(),
            "duration" to minutes,
            "notes" to "Imported from Health Connect",
            "exercises" to JSONArray()
        )
    }
}

/** Optional Health Connect read-only sync for sleep, steps, and workouts. */
object HealthConnectSync {
    val REQUIRED_PERMISSIONS: Set<String> = setOf(
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
    )

    fun availabilityStatus(context: Context): Int = HealthConnectClient.getSdkStatus(context)

    fun isAvailable(context: Context): Boolean =
        availabilityStatus(context) == HealthConnectClient.SDK_AVAILABLE

    suspend fun hasAllPermissions(context: Context): Boolean {
        if (!isAvailable(context)) return false
        return runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(REQUIRED_PERMISSIONS)
        }.getOrDefault(false)
    }

    suspend fun syncLastDays(
        context: Context,
        store: LocalStore,
        days: Long = 14L
    ): Result<HealthSyncResult> = runCatching {
        check(isAvailable(context)) { "Health Connect is not available on this device." }
        val client = HealthConnectClient.getOrCreate(context)
        val granted = client.permissionController.getGrantedPermissions()
        check(granted.containsAll(REQUIRED_PERMISSIONS)) { "Health Connect permissions are not granted." }

        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val start = LocalDate.now(zone).minusDays(days).atStartOfDay(zone).toInstant()
        val todayStart = LocalDate.now(zone).atStartOfDay(zone).toInstant()

        val existingSleeps = store.all("sleep")
        val existingWorkouts = store.all("gym_workout")

        val sleepRecords = client.readRecords(
            ReadRecordsRequest(SleepSessionRecord::class, TimeRangeFilter.between(start, now))
        ).records
        var sleepImported = 0
        for (rec in sleepRecords) {
            val hcId = rec.metadata.id
            if (HealthConnectMapper.alreadyImported(existingSleeps, hcId)) continue
            val mapped = HealthConnectMapper.mapSleep(hcId, rec.startTime, rec.endTime, zone) ?: continue
            if (store.put("sleep", mapped)) sleepImported++
        }

        val exerciseRecords = client.readRecords(
            ReadRecordsRequest(ExerciseSessionRecord::class, TimeRangeFilter.between(start, now))
        ).records
        var workoutsImported = 0
        for (rec in exerciseRecords) {
            val hcId = rec.metadata.id
            if (HealthConnectMapper.alreadyImported(existingWorkouts, hcId)) continue
            val title = rec.title?.takeIf { it.isNotBlank() } ?: "Workout"
            val mapped = HealthConnectMapper.mapWorkout(hcId, title, rec.startTime, rec.endTime, zone) ?: continue
            if (store.put("gym_workout", mapped)) workoutsImported++
        }

        val stepsRecords = client.readRecords(
            ReadRecordsRequest(StepsRecord::class, TimeRangeFilter.between(todayStart, now))
        ).records
        val todaySteps = stepsRecords.sumOf { it.count }

        val timestamp = LocalDateTime.now(zone).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US))
        store.setSetting("hc_today_steps", todaySteps.toString())
        store.setSetting("hc_last_sync", timestamp)
        HealthSyncResult(sleepImported, workoutsImported, todaySteps)
    }
}

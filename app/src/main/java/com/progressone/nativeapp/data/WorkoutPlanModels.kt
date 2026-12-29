package com.progressone.nativeapp.data

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.math.roundToInt

data class WorkoutPlanExercise(
    val name: String,
    val sets: Int,
    val reps: String,
    val restSec: Int = 90,
    val notes: String = "",
)

data class WorkoutPlanDay(
    val title: String,
    val focus: String = "",
    val exercises: List<WorkoutPlanExercise>,
)

data class WorkoutPlan(
    val id: String = LocalStore.freshId(),
    val name: String,
    val goal: String = "general",
    val daysPerWeek: Int = 1,
    val source: String = "offline_template", // "ai" | "ocr" | "offline_template"
    val createdDate: String = LocalDate.now().toString(),
    val notes: String = "",
    val days: List<WorkoutPlanDay>,
)

/** Strict parser, validator, serializer and offline template builder for workout plans. */
object WorkoutPlanValidator {
    private val thinkBlock = Regex("""<think>.*?</think>\s*""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val fenceBlock = Regex("""```(?:json)?\s*(.*?)\s*```""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val firstRepsInt = Regex("""(\d{1,3})""")
    val ALLOWED_SOURCES = setOf("ai", "ocr", "pdf", "offline_template", "manual")

    fun parseAndValidateJson(
        rawText: String,
        source: String = "ai",
        todayIso: String = LocalDate.now().toString(),
    ): Result<WorkoutPlan> = runCatching {
        val withoutThink = thinkBlock.replace(rawText, "").trim()
        val unfenced = fenceBlock.find(withoutThink)?.groupValues?.getOrNull(1)?.trim() ?: withoutThink
        val start = unfenced.indexOf('{')
        val end = unfenced.lastIndexOf('}')
        require(start >= 0 && end > start) { "Response does not contain a valid JSON object." }
        val json = JSONObject(unfenced.substring(start, end + 1))

        val name = json.optString("name").trim()
        require(name.isNotBlank() && name.length <= 120) { "Plan name is missing or too long." }

        val daysArray = json.optJSONArray("days") ?: error("Plan days array is missing.")
        require(daysArray.length() in 1..7) { "Plan must contain between 1 and 7 days." }

        val parsedDays = mutableListOf<WorkoutPlanDay>()
        for (d in 0 until daysArray.length()) {
            val dayObj = daysArray.optJSONObject(d) ?: error("Day ${d + 1} is malformed.")
            val title = dayObj.optString("title").trim()
            require(title.isNotBlank() && title.length <= 100) { "Day ${d + 1} title is missing." }
            val focus = dayObj.optString("focus").trim().take(120)
            val exArray = dayObj.optJSONArray("exercises") ?: error("Day ${d + 1} exercises are missing.")
            require(exArray.length() in 1..20) { "Day ${d + 1} must contain between 1 and 20 exercises." }

            val exercises = mutableListOf<WorkoutPlanExercise>()
            for (e in 0 until exArray.length()) {
                val exObj = exArray.optJSONObject(e) ?: error("Exercise ${e + 1} on day ${d + 1} is malformed.")
                val exName = exObj.optString("name").trim()
                require(exName.isNotBlank() && exName.length <= 120) {
                    "Exercise name missing on day ${d + 1}."
                }
                val sets = exObj.optInt("sets", -1)
                require(sets in 1..12) { "Sets for '$exName' must be between 1 and 12." }
                val reps = exObj.optString("reps").trim()
                require(reps.isNotBlank() && reps.length <= 32) { "Reps missing for '$exName'." }
                val restSec = exObj.optInt("restSec", exObj.optInt("rest", 90))
                require(restSec in 15..600) { "Rest for '$exName' must be between 15 and 600 seconds." }
                val notes = exObj.optString("notes").trim().take(160)
                exercises += WorkoutPlanExercise(exName, sets, reps, restSec, notes)
            }
            parsedDays += WorkoutPlanDay(title, focus, exercises)
        }

        val cleanSource = if (source in ALLOWED_SOURCES) source else "manual"
        val goal = json.optString("planGoal").ifBlank { json.optString("goal") }.trim().ifBlank { "general" }.take(60)
        val notes = json.optString("notes").trim().take(300)
        WorkoutPlan(
            name = name,
            goal = goal,
            daysPerWeek = parsedDays.size,
            source = cleanSource,
            createdDate = todayIso,
            notes = notes,
            days = parsedDays,
        )
    }

    fun toJson(plan: WorkoutPlan): JSONObject = JSONObject().apply {
        put("id", plan.id.ifBlank { LocalStore.freshId() })
        put("name", plan.name.trim().take(120))
        put("planGoal", plan.goal.trim().take(60))
        put("daysPerWeek", plan.days.size.coerceIn(1, 7))
        put("source", if (plan.source in ALLOWED_SOURCES) plan.source else "manual")
        put("date", if (InputValidation.isValidDate(plan.createdDate)) plan.createdDate else LocalDate.now().toString())
        if (plan.notes.isNotBlank()) put("notes", plan.notes.trim().take(300))
        put("days", JSONArray().apply {
            plan.days.forEach { day ->
                put(JSONObject().apply {
                    put("title", day.title.trim().take(100))
                    if (day.focus.isNotBlank()) put("focus", day.focus.trim().take(120))
                    put("exercises", JSONArray().apply {
                        day.exercises.forEach { ex ->
                            put(JSONObject().apply {
                                put("name", ex.name.trim().take(120))
                                put("sets", ex.sets.coerceIn(1, 12))
                                put("reps", ex.reps.trim().take(32))
                                put("restSec", ex.restSec.coerceIn(15, 600))
                                if (ex.notes.isNotBlank()) put("notes", ex.notes.trim().take(160))
                            })
                        }
                    })
                })
            }
        })
    }

    fun fromJson(obj: JSONObject): WorkoutPlan? {
        val name = obj.optString("name").trim()
        if (name.isBlank() || name.length > 120) return null
        val daysArr = obj.optJSONArray("days") ?: return null
        if (daysArr.length() !in 1..7) return null
        val days = mutableListOf<WorkoutPlanDay>()
        for (d in 0 until daysArr.length()) {
            val dayObj = daysArr.optJSONObject(d) ?: return null
            val title = dayObj.optString("title").trim()
            if (title.isBlank() || title.length > 100) return null
            val exArr = dayObj.optJSONArray("exercises") ?: return null
            if (exArr.length() !in 1..20) return null
            val exercises = mutableListOf<WorkoutPlanExercise>()
            for (e in 0 until exArr.length()) {
                val exObj = exArr.optJSONObject(e) ?: return null
                val exName = exObj.optString("name").trim()
                val sets = exObj.optInt("sets", 0)
                val reps = exObj.optString("reps").trim()
                val restSec = exObj.optInt("restSec", 90)
                if (exName.isBlank() || sets !in 1..12 || reps.isBlank() || restSec !in 15..600) return null
                exercises += WorkoutPlanExercise(exName, sets, reps, restSec, exObj.optString("notes").trim())
            }
            days += WorkoutPlanDay(title, dayObj.optString("focus").trim(), exercises)
        }
        val source = obj.optString("source").ifBlank { "manual" }
        val date = obj.optString("date").takeIf { InputValidation.isValidDate(it) } ?: LocalDate.now().toString()
        return WorkoutPlan(
            id = obj.optString("id").ifBlank { LocalStore.freshId() },
            name = name,
            goal = obj.optString("planGoal").ifBlank { obj.optString("goal") }.trim().ifBlank { "general" },
            daysPerWeek = days.size,
            source = if (source in ALLOWED_SOURCES) source else "manual",
            createdDate = date,
            notes = obj.optString("notes").trim(),
            days = days,
        )
    }

    /** Converts a plan day into the template JSON format consumed by GymSession. */
    fun dayToGymTemplate(planName: String, day: WorkoutPlanDay, stableId: String? = null): JSONObject = JSONObject().apply {
        put("id", stableId ?: "plan_${LocalStore.freshId().take(8)}")
        put("name", "$planName · ${day.title}".take(100))
        put("type", "hybrid")
        put("exercises", JSONArray().apply {
            day.exercises.forEachIndexed { idx, ex ->
                val targetReps = firstRepsInt.find(ex.reps)?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 200) ?: 10
                val isBodyweight = ex.name.contains("pull-up", true) ||
                    ex.name.contains("push-up", true) ||
                    ex.name.contains("dip", true) ||
                    ex.name.contains("plank", true) ||
                    ex.name.contains("trazion", true) ||
                    ex.name.contains("piegament", true)
                put(JSONObject().apply {
                    put("id", "p_${idx}_${ex.name.hashCode()}")
                    put("name", ex.name)
                    put("rest", ex.restSec.coerceIn(15, 600))
                    put("bodyweight", isBodyweight)
                    put("sets", JSONArray().apply {
                        repeat(ex.sets.coerceIn(1, 12)) {
                            put(JSONObject().put("reps", targetReps).put("weight", 0.0))
                        }
                    })
                })
            }
        })
    }

    /**
     * Replaces active gym_template entries with this plan's days so the imported
     * PDF/sheet plan immediately drives Gym's workout program.
     */
    fun applyPlanAsTemplates(store: LocalStore, plan: WorkoutPlan): Int {
        store.all("gym_template").forEach { existing ->
            val oldId = existing.optString("id")
            if (oldId.isNotBlank()) store.remove("gym_template", oldId)
        }
        var applied = 0
        plan.days.forEachIndexed { idx, day ->
            val stableId = "plan_${plan.id.take(12)}_d$idx"
            val tpl = dayToGymTemplate(plan.name, day, stableId = stableId)
            tpl.put("planId", plan.id)
            if (store.put("gym_template", tpl)) applied++
        }
        if (applied > 0) {
            store.setSetting("active_workout_plan_id", plan.id)
        }
        return applied
    }

    /** Honest deterministic template built locally from GymDefaults and user profile (never labelled AI). */
    fun buildOfflineTemplatePlan(
        discipline: String,
        weightKg: Double? = null,
        heightCm: Double? = null,
        goal: String = "strength",
    ): WorkoutPlan {
        val templates = GymDefaults.templatesFor(discipline)
        val days = templates.map { tpl ->
            val exArr = tpl.optJSONArray("exercises") ?: JSONArray()
            val exercises = (0 until exArr.length()).mapNotNull { i ->
                val ex = exArr.optJSONObject(i) ?: return@mapNotNull null
                val setsArr = ex.optJSONArray("sets") ?: JSONArray()
                val reps = setsArr.optJSONObject(0)?.optInt("reps", 10)?.toString() ?: "10"
                WorkoutPlanExercise(
                    name = ex.optString("name"),
                    sets = setsArr.length().coerceIn(1, 12),
                    reps = reps,
                    restSec = ex.optInt("rest", 90).coerceIn(15, 600),
                )
            }
            WorkoutPlanDay(
                title = tpl.optString("name"),
                focus = discipline,
                exercises = exercises,
            )
        }
        val profileNote = if (weightKg != null && weightKg > 0 && heightCm != null && heightCm > 0) {
            "Offline template (${weightKg.roundToInt()} kg, ${heightCm.roundToInt()} cm) — adjust loads manually."
        } else {
            "Offline template from app defaults — adjust loads manually."
        }
        val label = when (discipline) {
            "calisthenics" -> "Calisthenics Starter"
            "hybrid" -> "Hybrid Split"
            else -> "Upper / Lower Starter"
        }
        return WorkoutPlan(
            name = label,
            goal = goal,
            daysPerWeek = days.size,
            source = "offline_template",
            createdDate = LocalDate.now().toString(),
            notes = profileNote,
            days = days,
        )
    }
}

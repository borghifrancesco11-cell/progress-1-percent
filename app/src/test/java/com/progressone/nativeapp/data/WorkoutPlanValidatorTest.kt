package com.progressone.nativeapp.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutPlanValidatorTest {
    @Test
    fun parsesValidAndFencedJsonAndStripsThinking() {
        val raw = """
            <think>plan thinking</think>
            ```json
            {
              "name": "Upper Lower 2d",
              "goal": "hypertrophy",
              "notes": "Focus on form",
              "days": [
                {
                  "title": "Upper A",
                  "focus": "Chest and Back",
                  "exercises": [
                    {"name": "Bench Press", "sets": 4, "reps": "6-8", "restSec": 120},
                    {"name": "Pull-up", "sets": 3, "reps": "8-10", "restSec": 90}
                  ]
                }
              ]
            }
            ```
        """.trimIndent()
        val parsed = WorkoutPlanValidator.parseAndValidateJson(raw, source = "ai", todayIso = "2026-12-28")
        assertTrue(parsed.isSuccess)
        val plan = parsed.getOrThrow()
        assertEquals("Upper Lower 2d", plan.name)
        assertEquals("ai", plan.source)
        assertEquals(1, plan.days.size)
        assertEquals(2, plan.days[0].exercises.size)
        assertEquals("6-8", plan.days[0].exercises[0].reps)
        assertEquals(120, plan.days[0].exercises[0].restSec)
    }

    @Test
    fun rejectsMalformedOrOutOfRangeJson() {
        assertTrue(WorkoutPlanValidator.parseAndValidateJson("not json").isFailure)
        assertTrue(WorkoutPlanValidator.parseAndValidateJson("""{"name":"Empty","days":[]}""").isFailure)
        assertTrue(
            WorkoutPlanValidator.parseAndValidateJson(
                """{"name":"BadSets","days":[{"title":"D1","exercises":[{"name":"Squat","sets":99,"reps":"5","restSec":90}]}]}"""
            ).isFailure
        )
        assertTrue(
            WorkoutPlanValidator.parseAndValidateJson(
                """{"name":"MissingReps","days":[{"title":"D1","exercises":[{"name":"Squat","sets":3,"reps":"","restSec":90}]}]}"""
            ).isFailure
        )
        assertTrue(
            WorkoutPlanValidator.parseAndValidateJson(
                """{"name":"BadRest","days":[{"title":"D1","exercises":[{"name":"Squat","sets":3,"reps":"5","restSec":5}]}]}"""
            ).isFailure
        )
    }

    @Test
    fun roundTripsJsonAndConvertsDayToGymTemplate() {
        val original = WorkoutPlan(
            id = "wp-test-1",
            name = "Strength Split",
            goal = "strength",
            daysPerWeek = 1,
            source = "ocr",
            createdDate = "2026-12-28",
            notes = "Verified manually",
            days = listOf(
                WorkoutPlanDay(
                    title = "Day 1",
                    focus = "Push",
                    exercises = listOf(
                        WorkoutPlanExercise("Barbell Bench Press", 4, "8-10", 120),
                        WorkoutPlanExercise("Pull-up", 3, "8", 90),
                    ),
                )
            ),
        )
        val json = WorkoutPlanValidator.toJson(original)
        val restored = WorkoutPlanValidator.fromJson(json)
        assertNotNull(restored)
        assertEquals(original.id, restored!!.id)
        assertEquals(original.name, restored.name)
        assertEquals(original.source, restored.source)
        assertEquals(2, restored.days[0].exercises.size)

        val tpl = WorkoutPlanValidator.dayToGymTemplate(original.name, original.days[0])
        val exArr = tpl.getJSONArray("exercises")
        assertEquals(2, exArr.length())
        assertEquals(4, exArr.getJSONObject(0).getJSONArray("sets").length())
        assertEquals(8, exArr.getJSONObject(0).getJSONArray("sets").getJSONObject(0).getInt("reps"))
        assertTrue(exArr.getJSONObject(1).getBoolean("bodyweight"))

        assertNull(WorkoutPlanValidator.fromJson(org.json.JSONObject().put("name", "NoDays")))
    }

    @Test
    fun buildsHonestOfflineTemplatePlan() {
        val plan = WorkoutPlanValidator.buildOfflineTemplatePlan("calisthenics", weightKg = 72.0, heightCm = 178.0)
        assertEquals("offline_template", plan.source)
        assertTrue(plan.days.isNotEmpty())
        assertTrue(plan.notes.contains("Offline template"))
    }

    @Test
    fun newEntityTypesPassLocalStoreValidation() {
        val plan = WorkoutPlanValidator.buildOfflineTemplatePlan("gym", weightKg = 75.0, heightCm = 180.0)
        val planObj = WorkoutPlanValidator.toJson(plan)
        assertNotNull(LocalStoreValidation.sanitizeEntity("workout_plan", planObj))

        val physiqueObj = LocalStore.obj(
            "id" to "phys-val-1",
            "angle" to "front",
            "date" to "2026-12-28",
            "photo" to "physique_abc.jpg",
        )
        assertNotNull(LocalStoreValidation.sanitizeEntity("physique_photo", physiqueObj))

        val bioObj = HealthConnectMapper.mapBiometric("bio-val-1", "2026-12-28", "rhr", 58.0, "bpm")!!
        assertNotNull(LocalStoreValidation.sanitizeEntity("biometric", bioObj))
    }
}

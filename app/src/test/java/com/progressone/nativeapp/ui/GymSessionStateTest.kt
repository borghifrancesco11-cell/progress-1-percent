package com.progressone.nativeapp.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GymSessionStateTest {
    @Test
    fun `active workout survives a save and restore cycle`() {
        val original = GymSessionState(
            templateJson = """{"id":"template-1","name":"Strength"}""",
            exercises = listOf(
                GymExercise(
                    name = "Squat",
                    rest = 90,
                    bodyweight = false,
                    sets = listOf(
                        GymSet(reps = 8, weight = 60.0, done = true),
                        GymSet(reps = 6, weight = 70.0, done = false),
                    ),
                ),
            ),
            elapsedSeconds = 725,
            restRemaining = 43,
        )

        val encoded = GymSessionStateCodec.encode(original)
        val restored = GymSessionStateCodec.decode(encoded)

        assertNotNull(restored)
        assertEquals(original.templateJson, restored!!.templateJson)
        assertEquals(original.elapsedSeconds, restored.elapsedSeconds)
        assertEquals(original.restRemaining, restored.restRemaining)
        assertEquals(1, restored.exercises.size)
        assertEquals(2, restored.exercises.first().sets.size)
        assertTrue(restored.exercises.first().sets.first().done)
        assertEquals(60.0, restored.exercises.first().sets.first().weight, 0.000_001)
    }

    @Test
    fun `active workout preserves attached workout photo across save and restore`() {
        val original = GymSessionState(
            templateJson = """{"id":"open_gym","name":"Open Gym"}""",
            exercises = emptyList(),
            elapsedSeconds = 180,
            restRemaining = 0,
            photo = "gym_test_photo.jpg",
        )
        val restored = GymSessionStateCodec.decode(GymSessionStateCodec.encode(original))
        assertNotNull(restored)
        assertEquals("gym_test_photo.jpg", restored!!.photo)
    }

    @Test
    fun `invalid persisted workout payload is rejected instead of partially restored`() {
        assertEquals(null, GymSessionStateCodec.decode("not-json"))
        assertEquals(null, GymSessionStateCodec.decode("""{"template":"not-json"}"""))
    }
}

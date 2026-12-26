package com.progressone.nativeapp

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.progressone.nativeapp.data.GymDefaults
import com.progressone.nativeapp.data.HomeProgressEngine
import com.progressone.nativeapp.data.LocalCoachEngine
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.Metrics
import com.progressone.nativeapp.data.enabledModuleIds
import com.progressone.nativeapp.foodvision.Food101Classifier
import com.progressone.nativeapp.foodvision.FoodDatabase
import com.progressone.nativeapp.foodvision.MacroModel
import com.progressone.nativeapp.ui.AppSnapshot
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** End-to-end instrumented verification of all app modules, AI models, and coach engines. */
@RunWith(AndroidJUnit4::class)
class AppFunctionalInstrumentedTest {

    @Test
    fun allModulesAndEnginesWorkEndToEnd() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = LocalStore(context)
        val today = LocalDate.now().toString()

        // 1. Settings & physical profile
        store.setSetting("user_weight_kg", "72.5")
        store.setSetting("user_height_cm", "178")
        store.setSetting("sleep_target_hours", "8")

        // 2. Gym & Open Gym workout
        GymDefaults.seedIfEmpty(store)
        assertTrue(store.all("gym_template").isNotEmpty())
        store.put(
            "gym_workout",
            LocalStore.obj(
                "name" to "Open Gym",
                "date" to today,
                "duration" to 45,
                "exercises" to JSONArray().put(
                    JSONObject()
                        .put("name", "Bench Press")
                        .put("sets", JSONArray().put(JSONObject().put("reps", 10).put("weight", 60.0).put("done", true)))
                )
            )
        )

        // 3. Food + AI assets verification
        assertTrue(FoodDatabase.allDishes().isNotEmpty())
        runBlocking {
            assertTrue(MacroModel.prepare(context))
            assertTrue(MacroModel.isReady())
            val visionResult = Food101Classifier.prepare(context)
            if (Food101Classifier.isModelInstalled(context)) {
                assertTrue(visionResult.isSuccess)
            } else {
                assertTrue(visionResult.exceptionOrNull() is Food101Classifier.ModelNotDownloadedException)
            }
        }
        store.put(
            "food",
            LocalStore.obj(
                "name" to "Grilled Salmon",
                "meal" to "Lunch",
                "date" to today,
                "kcal" to 520.0,
                "protein" to 42.0,
                "carbs" to 12.0,
                "fat" to 30.0,
                "nutritionKnown" to true
            )
        )

        // 4. Sleep, Tracker, Tasks, School, Money, Challenges
        store.put("sleep", LocalStore.obj("date" to today, "minutes" to 460, "quality" to 4))
        val tracker = LocalStore.obj("id" to "test_hydration", "name" to "Hydration", "target" to 2.0, "unit" to "L")
        store.put("tracker", tracker)
        store.saveEntry("test_hydration", today, 2.0, "done")
        store.put("task", LocalStore.obj("title" to "Review PR", "dueDate" to today, "done" to false))
        val subj = LocalStore.obj("id" to "test_math", "name" to "Math")
        store.put("subject", subj)
        store.put("grade", LocalStore.obj("subject" to "test_math", "value" to 9.0, "weight" to 1.0, "date" to today))
        store.put("transaction", LocalStore.obj("title" to "Groceries", "amount" to 25.0, "type" to "expense", "date" to today))
        store.put("challenge", LocalStore.obj("title" to "30d Walk", "finished" to false))

        // 5. Snapshot, HomeProgressEngine & Orchestrator Coach Engine
        val snapshot = AppSnapshot.load(store)
        val enabled = store.enabledModuleIds()
        val progress = HomeProgressEngine.calculate(
            snapshot = snapshot,
            enabledModules = enabled,
            socialScore = null,
            date = today,
            today = LocalDate.parse(today),
            sleepTargetHours = 8.0,
            lookbackDays = 7
        )
        assertTrue(progress.dailyBreakdown.score in 1..100)
        assertTrue(progress.streak >= 1)

        val homeCoach = LocalCoachEngine.home(snapshot, enabled, progress.dailyBreakdown.score, 8.0, today)
        assertTrue(homeCoach.title.isNotBlank())
        assertTrue(homeCoach.message.isNotBlank())
        assertEquals(1, snapshot.gymWorkouts.count { it.optString("name") == "Open Gym" })
        assertTrue(Metrics.weightedAverage(snapshot.grades) != null)
    }
}

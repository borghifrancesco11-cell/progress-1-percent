package com.progressone.nativeapp.debug

import android.content.Context
import android.content.Intent
import com.progressone.nativeapp.data.KnowledgeCatalog
import com.progressone.nativeapp.data.KnowledgeEngine
import com.progressone.nativeapp.data.LocalStore
import com.progressone.nativeapp.data.ModulePreferences
import com.progressone.nativeapp.data.setModuleEnabled
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/**
 * DEBUG-ONLY showcase dataset seeder for populated Play/GitHub screenshots.
 * Never compiled into release builds (release sourceSet supplies an empty no-op).
 */
object ShowcaseSeeder {
    fun maybeSeed(context: Context, intent: Intent?, store: LocalStore) {
        if (intent?.getBooleanExtra("debug_seed_showcase", false) != true) return

        val theme = intent.getStringExtra("debug_theme")?.takeIf { it in setOf("oled", "light") } ?: "oled"
        val lang = intent.getStringExtra("debug_lang")?.takeIf { it in setOf("en", "it") } ?: "en"
        val today = LocalDate.now()
        val todayIso = today.toString()

        // Reset DB rows cleanly so screenshots are deterministic across runs.
        val db = store.writableDatabase
        db.beginTransaction()
        try {
            db.delete("entities", null, null)
            db.delete("entries", null, null)
            db.delete("settings", null, null)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }

        // Core settings & Full Suite enabled
        store.setSetting("onboarding_complete", "true")
        store.setSetting("ui_theme", theme)
        store.setSetting("app_language", lang)
        store.setSetting("food_target_kcal", "2200")
        store.setSetting("food_target_protein", "135")
        store.setSetting("food_target_carbs", "240")
        store.setSetting("food_target_fat", "70")
        store.setSetting("sleep_target_hours", "8")
        store.setSetting("user_name", "Alex")
        store.setSetting("user_weight_kg", "74")
        store.setSetting("user_height_cm", "179")
        store.setSetting("budget_${todayIso.take(7)}", "800")
        ModulePreferences.all.filter { ModulePreferences.canDisable(it.id) }.forEach { mod ->
            store.setModuleEnabled(mod.id, true)
        }

        // 4 habits (3 done today -> strong realistic progress)
        val hWater = LocalStore.obj("id" to "demo_h_water", "name" to "Drink 2L water", "type" to "counter", "target" to 8.0, "step" to 1.0, "unit" to "glasses", "frequency" to "daily", "bad" to false, "archived" to false)
        val hRead = LocalStore.obj("id" to "demo_h_read", "name" to "Deep reading · 25 min", "type" to "habit", "target" to 1.0, "frequency" to "daily", "bad" to false, "archived" to false)
        val hSteps = LocalStore.obj("id" to "demo_h_steps", "name" to "10,000 steps", "type" to "habit", "target" to 1.0, "frequency" to "daily", "bad" to false, "archived" to false)
        val hMobility = LocalStore.obj("id" to "demo_h_mob", "name" to "Evening mobility", "type" to "habit", "target" to 1.0, "frequency" to "daily", "bad" to false, "archived" to false)
        listOf(hWater, hRead, hSteps, hMobility).forEach { store.put("tracker", it) }

        // 3 tasks due today (2 done, 1 open)
        store.put("task", LocalStore.obj("id" to "demo_t1", "name" to "Review Q4 notes", "due" to todayIso, "done" to true, "completedAt" to todayIso, "completedHistory" to JSONArray().put(todayIso)))
        store.put("task", LocalStore.obj("id" to "demo_t2", "name" to "Order running shoes", "due" to todayIso, "done" to true, "completedAt" to todayIso, "completedHistory" to JSONArray().put(todayIso)))
        store.put("task", LocalStore.obj("id" to "demo_t3", "name" to "Prepare weekly meal list", "due" to todayIso, "done" to false))

        // 6 weeks of rich daily history (guaranteed 14+ day streak + realistic green heatmap variation)
        for (daysAgo in 0..42) {
            val d = today.minusDays(daysAgo.toLong())
            val iso = d.toString()
            val active = daysAgo <= 14 || (daysAgo % 4 != 0)
            if (!active) continue

            // Habits
            if (daysAgo == 0) {
                store.saveEntry("demo_h_water", iso, 8.0, "done")
                store.saveEntry("demo_h_read", iso, 1.0, "done")
                store.saveEntry("demo_h_steps", iso, 1.0, "done")
            } else {
                store.saveEntry("demo_h_water", iso, if (daysAgo % 3 == 0) 6.0 else 8.0, "done")
                store.saveEntry("demo_h_read", iso, 1.0, "done")
                if (daysAgo % 2 == 0) store.saveEntry("demo_h_steps", iso, 1.0, "done")
                if (daysAgo % 3 == 1) store.saveEntry("demo_h_mob", iso, 1.0, "done")
            }

            // Sleep + Watch biometrics
            val sleepMin = when (daysAgo % 5) {
                0 -> 465
                1 -> 445
                2 -> 490
                3 -> 430
                else -> 470
            }
            store.put(
                "sleep",
                LocalStore.obj(
                    "id" to "demo_sleep_$daysAgo",
                    "date" to iso,
                    "bed" to "23:15",
                    "wake" to if (sleepMin >= 465) "07:00" else "06:40",
                    "minutes" to sleepMin,
                    "quality" to if (sleepMin >= 460) 4 else 3,
                    "source" to "health_connect"
                )
            )
            if (daysAgo <= 7) {
                store.put("biometric", LocalStore.obj("id" to "demo_rhr_$daysAgo", "date" to iso, "kind" to "rhr", "value" to 54.0 + (daysAgo % 3), "source" to "health_connect"))
                store.put("biometric", LocalStore.obj("id" to "demo_hrv_$daysAgo", "date" to iso, "kind" to "hrv", "value" to 64.0 - (daysAgo % 4), "source" to "health_connect"))
            }

            // Gym workouts (~4x/week, including today)
            if (daysAgo == 0 || daysAgo in setOf(2, 4, 6, 9, 11, 13, 16, 18, 21, 25, 29, 34, 38)) {
                val label = when (daysAgo % 3) {
                    0 -> "Upper Strength"
                    1 -> "Lower Power"
                    else -> "Zone 2 Run"
                }
                store.put(
                    "gym_workout",
                    LocalStore.obj(
                        "id" to "demo_gym_$daysAgo",
                        "name" to label,
                        "date" to iso,
                        "duration" to if (daysAgo == 0) 48 else 42 + (daysAgo % 15),
                        "exercises" to JSONArray().put(
                            JSONObject().put("name", "Bench Press").put(
                                "sets",
                                JSONArray().put(JSONObject().put("weight", 80.0).put("reps", 8.0))
                            )
                        )
                    )
                )
            }
        }

        // Today's Nutrition (1,680 / 2,200 kcal · 112 g protein)
        store.put(
            "food",
            LocalStore.obj(
                "id" to "demo_food_1",
                "name" to "Greek yogurt, oats & berries",
                "meal" to "Breakfast",
                "date" to todayIso,
                "kcal" to 540.0,
                "protein" to 38.0,
                "carbs" to 62.0,
                "fat" to 14.0,
                "foodScore" to 88,
                "nutritionKnown" to true
            )
        )
        store.put(
            "food",
            LocalStore.obj(
                "id" to "demo_food_2",
                "name" to "Salmon bowl with brown rice",
                "meal" to "Lunch",
                "date" to todayIso,
                "kcal" to 720.0,
                "protein" to 48.0,
                "carbs" to 68.0,
                "fat" to 26.0,
                "foodScore" to 92,
                "nutritionKnown" to true
            )
        )
        store.put(
            "food",
            LocalStore.obj(
                "id" to "demo_food_3",
                "name" to "Almonds & espresso",
                "meal" to "Snack",
                "date" to todayIso,
                "kcal" to 420.0,
                "protein" to 26.0,
                "carbs" to 30.0,
                "fat" to 20.0,
                "foodScore" to 82,
                "nutritionKnown" to true
            )
        )

        // Sophia Daily Knowledge Studio: 9 completed lessons across disciplines + 7-day streak
        val todayLessonId = KnowledgeEngine.todayLesson(today).id
        val completedOrder = listOf(
            "phil_control",
            "hist_printing",
            "sci_neuroplasticity",
            "econ_opportunity",
            "geo_chokepoints",
            "psy_habits",
            "lit_wabisabi",
            "sci_circadian",
            todayLessonId
        ).distinct()
        completedOrder.forEachIndexed { idx, lessonId ->
            val daysAgo = (completedOrder.lastIndex - idx).coerceAtLeast(0)
            val score = if (idx % 3 == 1) 2 else 3
            KnowledgeEngine.saveLessonResult(
                store = store,
                lessonId = lessonId,
                date = today.minusDays(daysAgo.toLong()).toString(),
                quizScore = score,
                quizTotal = 3,
                bookmarked = idx in setOf(0, 2, 5)
            )
        }
        // Bookmark one unread lesson so Saved filter feels alive
        KnowledgeCatalog.all.firstOrNull { it.id !in completedOrder }?.let { extra ->
            KnowledgeEngine.toggleBookmark(store, extra.id)
        }

        // Finance, School, Wardrobe & Challenges glance chips
        store.put("transaction", LocalStore.obj("id" to "demo_tx_1", "title" to "Groceries", "type" to "expense", "amount" to 185.0, "date" to todayIso))
        store.put("transaction", LocalStore.obj("id" to "demo_tx_2", "title" to "Transport pass", "type" to "expense", "amount" to 48.0, "date" to today.minusDays(3).toString()))
        store.put("subject", LocalStore.obj("id" to "demo_subj_1", "name" to "Algorithms"))
        store.put("grade", LocalStore.obj("id" to "demo_gr_1", "subjectId" to "demo_subj_1", "value" to 8.5, "weight" to 1.0, "date" to today.minusDays(5).toString()))
        store.put("exam", LocalStore.obj("id" to "demo_ex_1", "title" to "Macroeconomics", "date" to today.plusDays(6).toString()))
        store.put("garment", LocalStore.obj("id" to "demo_gar_1", "name" to "Pine wool overshirt", "category" to "Top"))
        store.put("garment", LocalStore.obj("id" to "demo_gar_2", "name" to "Charcoal chinos", "category" to "Bottom"))
        store.put("challenge", LocalStore.obj("id" to "demo_ch_1", "title" to "30-day reading sprint", "startDate" to today.minusDays(10).toString(), "endDate" to today.plusDays(20).toString(), "finished" to false))
        store.put("challenge", LocalStore.obj("id" to "demo_ch_2", "title" to "Zero late-night scrolling", "startDate" to today.minusDays(5).toString(), "endDate" to today.plusDays(25).toString(), "finished" to false))

        store.bumpRevision()
    }
}

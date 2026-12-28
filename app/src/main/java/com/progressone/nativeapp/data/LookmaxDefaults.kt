package com.progressone.nativeapp.data

import org.json.JSONObject
import java.time.LocalDate

/** Grounded, non-medical daily personal care & grooming defaults (Care & Look / lookmax). */
object LookmaxDefaults {
    val ALLOWED_PERIODS = setOf("am", "pm", "weekly")
    val ALLOWED_CATEGORIES = setOf("skincare", "grooming", "posture", "hydration", "hygiene", "style")
    val ALLOWED_PHOTO_ANGLES = setOf("front", "side", "posture")

    private fun item(
        id: String,
        title: String,
        period: String,
        category: String,
        note: String,
        sortOrder: Int,
        todayIso: String,
    ): JSONObject = LocalStore.obj(
        "id" to id,
        "title" to title,
        "period" to period,
        "category" to category,
        "note" to note,
        "sortOrder" to sortOrder,
        "active" to true,
        "isDefault" to true,
        "created" to todayIso,
    )

    fun defaultItems(todayIso: String = LocalDate.now().toString()): List<JSONObject> = listOf(
        // AM (4)
        item("lm_am_cleanse", "Gentle cleanser", "am", "skincare", "Lukewarm water and mild cleanser", 1, todayIso),
        item("lm_am_moisturize", "Moisturizer", "am", "skincare", "Lightweight daily hydration", 2, todayIso),
        item("lm_am_spf", "SPF 50", "am", "skincare", "Broad-spectrum protection before going out", 3, todayIso),
        item("lm_am_groom", "Grooming & style check", "am", "grooming", "Hair, beard and clean outfit check", 4, todayIso),
        // PM (3)
        item("lm_pm_cleanse", "Evening cleanse & moisturize", "pm", "skincare", "Remove SPF and dust before sleep", 5, todayIso),
        item("lm_pm_oral", "Oral & lip care", "pm", "grooming", "Brush, floss and lip balm", 6, todayIso),
        item("lm_pm_posture", "Posture reset (2 min)", "pm", "posture", "Neck, shoulders and stretch", 7, todayIso),
        // Weekly (4)
        item("lm_wk_exfoliate", "Gentle exfoliation", "weekly", "skincare", "Once or twice weekly as tolerated", 8, todayIso),
        item("lm_wk_trim", "Hair / beard / brow trim", "weekly", "grooming", "Keep lines tidy and natural", 9, todayIso),
        item("lm_wk_nails", "Nail care", "weekly", "grooming", "Trim and clean nails", 10, todayIso),
        item("lm_wk_pillow", "Change pillowcase", "weekly", "hygiene", "Fresh fabric for cleaner skin", 11, todayIso),
    )

    /** Seeds the default routine once per install. */
    fun seedIfEmpty(store: LocalStore) {
        if (store.setting("lookmax_seeded", "false") == "true") return
        if (store.all("lookmax_item").isEmpty()) {
            defaultItems().forEach { store.put("lookmax_item", it) }
        }
        store.setSetting("lookmax_seeded", "true")
    }

    /** Restores missing default steps without deleting custom items or completion history. */
    fun resetDefaults(store: LocalStore) {
        val existingIds = store.all("lookmax_item").map { it.optString("id") }.toSet()
        defaultItems().forEach { def ->
            if (def.optString("id") !in existingIds) {
                store.put("lookmax_item", def)
            }
        }
        store.setSetting("lookmax_seeded", "true")
    }
}

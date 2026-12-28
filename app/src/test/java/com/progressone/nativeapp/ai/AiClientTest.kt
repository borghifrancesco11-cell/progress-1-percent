package com.progressone.nativeapp.ai

import com.progressone.nativeapp.data.CoachInsight
import com.progressone.nativeapp.data.CoachTone
import com.progressone.nativeapp.data.ProgressBreakdown
import com.progressone.nativeapp.ui.AppSnapshot
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class AiClientTest {
    @Test fun settingsDefaultOffAndExcludeApiKeyFromBackup() {
        val defaults = AiSettings()
        assertFalse(defaults.enabled)
        assertFalse(defaults.isConfigured)
        assertTrue(AiSettings.KEY_API_KEY in AiSettings.BACKUP_EXCLUDED_KEYS)
        val filtered = AiSettings.stripExcluded(
            mapOf(
                AiSettings.KEY_ENABLED to "true",
                AiSettings.KEY_ENDPOINT to "https://example.com/v1",
                AiSettings.KEY_MODEL to "demo",
                AiSettings.KEY_API_KEY to "sk-super-secret"
            )
        )
        assertFalse(filtered.containsKey(AiSettings.KEY_API_KEY))
        assertEquals("demo", filtered[AiSettings.KEY_MODEL])
    }

    @Test fun endpointValidationAllowsLanHttpAndRejectsPublicHttp() {
        assertTrue(AiClient.validateEndpoint("http://192.168.1.42:11434/v1").isSuccess)
        assertTrue(AiClient.validateEndpoint("http://localhost:1234/v1").isSuccess)
        assertTrue(AiClient.validateEndpoint("https://integrate.api.nvidia.com/v1").isSuccess)
        assertTrue(AiClient.validateEndpoint("http://api.example.com/v1").isFailure)
        assertEquals(
            "https://example.com/v1/chat/completions",
            AiClient.resolveCompletionsUrl("https://example.com/v1")
        )
    }

    @Test fun contextBuilderExcludesPhotosNotesPiiAndPrivateRecords() {
        val snapshot = AppSnapshot(
            trackers = emptyList(),
            tasks = listOf(JSONObject().put("id", "t1").put("name", "Secret task text").put("due", "2026-12-20").put("done", false)),
            challenges = emptyList(),
            garments = listOf(JSONObject().put("id", "g1").put("photo", "private_shirt.png")),
            outfits = emptyList(), wears = emptyList(), subjects = emptyList(),
            grades = listOf(JSONObject().put("id", "gr1").put("value", 9.0)),
            exams = emptyList(),
            transactions = listOf(JSONObject().put("id", "tx1").put("title", "Bank secret").put("amount", 999.0)),
            packing = emptyList(), wishlist = emptyList(),
            foods = listOf(JSONObject().put("id", "f1").put("date", "2026-12-28").put("name", "Pasta").put("photo", "meal.jpg").put("kcal", 500.0).put("protein", 20.0).put("carbs", 70.0).put("fat", 12.0)),
            sleeps = listOf(JSONObject().put("id", "s1").put("date", "2026-12-28").put("minutes", 450).put("quality", 4).put("note", "Private dream note")),
            gymTemplates = emptyList(),
            gymWorkouts = listOf(JSONObject().put("id", "w1").put("date", "2026-12-28").put("name", "Upper").put("duration", 45).put("photo", "gym.jpg")),
            logs = emptyList(), goalGrade = 7.0, monthBudget = 500.0
        )
        val ctx = AiContextBuilder.buildCoachContext(
            snapshot = snapshot,
            enabledModules = setOf("track", "tasks", "food", "gym", "sleep"),
            breakdown = ProgressBreakdown(score = 72, moduleScores = mapOf("food" to 80)),
            streak = 4,
            date = "2026-12-28",
            language = "it"
        )
        val raw = ctx.toString()
        assertFalse(raw.contains("meal.jpg"))
        assertFalse(raw.contains("gym.jpg"))
        assertFalse(raw.contains("private_shirt.png"))
        assertFalse(raw.contains("Private dream note"))
        assertFalse(raw.contains("Bank secret"))
        assertFalse(raw.contains("Secret task text"))
        assertEquals(72, ctx.getInt("dailyScore"))
        assertEquals(500, ctx.getJSONObject("foodToday").getInt("kcal"))
    }

    @Test fun askCoachFallsBackSilentlyOnTimeoutOrError() = runBlocking {
        val fallback = CoachInsight("COACH", "Title", "Deterministic fallback", "Open", "track", CoachTone.NEUTRAL)
        val settings = AiSettings(enabled = true, endpoint = "https://example.com/v1", model = "test", timeoutSeconds = 5)
        val reply = AiClient.askCoach(
            settings = settings,
            contextJson = JSONObject().put("dailyScore", 50),
            fallback = fallback,
            language = "en",
            transport = { _, _, _, _ -> Result.failure(java.net.SocketTimeoutException("timed out")) }
        )
        assertFalse(reply.isAi)
        assertEquals("Deterministic fallback", reply.text)
    }
}

package com.progressone.nativeapp.ai

import com.progressone.nativeapp.data.LocalStore

/** Optional external OpenAI-compatible AI configuration; OFF by default, API key excluded from backups. */
data class AiSettings(
    val enabled: Boolean = false,
    val endpoint: String = "",
    val model: String = "",
    val apiKey: String = "",
    val timeoutSeconds: Int = DEFAULT_TIMEOUT_SECONDS
) {
    val isConfigured: Boolean
        get() = enabled && endpoint.trim().isNotBlank() && model.trim().isNotBlank()

    companion object {
        const val KEY_ENABLED = "ai_enabled"
        const val KEY_ENDPOINT = "ai_endpoint"
        const val KEY_MODEL = "ai_model"
        const val KEY_API_KEY = "ai_api_key"
        const val KEY_TIMEOUT_SEC = "ai_timeout_sec"
        const val DEFAULT_TIMEOUT_SECONDS = 25

        /** Secrets strictly excluded from every ZIP/JSON backup export and import. */
        val BACKUP_EXCLUDED_KEYS: Set<String> = setOf(KEY_API_KEY)

        fun load(store: LocalStore): AiSettings = AiSettings(
            enabled = store.setting(KEY_ENABLED, "false").equals("true", ignoreCase = true),
            endpoint = store.setting(KEY_ENDPOINT, "").trim(),
            model = store.setting(KEY_MODEL, "").trim(),
            apiKey = store.setting(KEY_API_KEY, ""),
            timeoutSeconds = store.setting(KEY_TIMEOUT_SEC, DEFAULT_TIMEOUT_SECONDS.toString())
                .toIntOrNull()?.coerceIn(5, 120) ?: DEFAULT_TIMEOUT_SECONDS
        )

        fun save(store: LocalStore, settings: AiSettings) {
            store.setSetting(KEY_ENABLED, settings.enabled.toString())
            store.setSetting(KEY_ENDPOINT, settings.endpoint.trim())
            store.setSetting(KEY_MODEL, settings.model.trim())
            store.setSetting(KEY_API_KEY, settings.apiKey)
            store.setSetting(KEY_TIMEOUT_SEC, settings.timeoutSeconds.coerceIn(5, 120).toString())
        }

        fun stripExcluded(settings: Map<String, String>): Map<String, String> =
            settings.filterKeys { it !in BACKUP_EXCLUDED_KEYS }
    }
}

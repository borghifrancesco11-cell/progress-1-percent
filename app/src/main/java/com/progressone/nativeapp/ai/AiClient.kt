package com.progressone.nativeapp.ai

import com.progressone.nativeapp.data.CoachInsight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class AiCoachReply(
    val text: String,
    val isAi: Boolean,
    val timestampHHmm: String,
    val host: String
)

/**
 * OpenAI-compatible HTTP client (/v1/chat/completions) for user-configured endpoints.
 * Public endpoints require HTTPS; HTTP cleartext is restricted strictly to private LAN / localhost.
 */
object AiClient {
    private val thinkBlock = Regex("""<think>.*?</think>\s*""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    private val hhmmFmt = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

    fun resolveCompletionsUrl(endpoint: String): String {
        val clean = endpoint.trim().trimEnd('/')
        return when {
            clean.endsWith("/chat/completions") -> clean
            clean.endsWith("/v1") -> "$clean/chat/completions"
            else -> "$clean/v1/chat/completions"
        }
    }

    fun isPrivateLanHost(host: String): Boolean {
        val h = host.trim().lowercase(Locale.ROOT)
        if (h == "localhost" || h == "127.0.0.1" || h == "10.0.2.2" || h.endsWith(".local") || h.endsWith(".lan")) {
            return true
        }
        val ipv4 = Regex("""^(\d{1,3})\.(\d{1,3})\.(\d{1,3})\.(\d{1,3})$""").matchEntire(h) ?: return false
        val octets = ipv4.groupValues.drop(1).map { it.toIntOrNull() ?: return false }
        if (octets.any { it !in 0..255 }) return false
        val (a, b) = octets
        return a == 10 || a == 127 || (a == 192 && b == 168) || (a == 172 && b in 16..31)
    }

    fun validateEndpoint(endpoint: String): Result<URL> = runCatching {
        val resolved = resolveCompletionsUrl(endpoint)
        val url = URL(resolved)
        val scheme = url.protocol.lowercase(Locale.ROOT)
        val host = url.host.orEmpty()
        require(host.isNotBlank()) { "Endpoint host is missing." }
        when (scheme) {
            "https" -> Unit
            "http" -> require(isPrivateLanHost(host)) {
                "HTTP is allowed only for private LAN/localhost endpoints (e.g. Ollama/LM Studio). Use HTTPS for public APIs."
            }
            else -> error("Unsupported URL scheme: $scheme")
        }
        url
    }

    fun extractAssistantContent(rawResponseJson: String): String? = runCatching {
        val root = JSONObject(rawResponseJson)
        val choices = root.optJSONArray("choices") ?: return null
        val first = choices.optJSONObject(0) ?: return null
        val message = first.optJSONObject("message") ?: return null
        val raw = message.optString("content").trim()
        val cleaned = thinkBlock.replace(raw, "").trim()
        cleaned.takeIf { it.isNotBlank() }
    }.getOrNull()

    internal fun executePost(
        url: URL,
        apiKey: String,
        body: JSONObject,
        timeoutSeconds: Int
    ): Result<String> = runCatching {
        val ms = (timeoutSeconds.coerceIn(5, 120)) * 1000
        val conn = (url.openConnection() as HttpURLConnection)
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = ms
            conn.readTimeout = ms
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Accept", "application/json")
            if (apiKey.isNotBlank()) {
                conn.setRequestProperty("Authorization", "Bearer ${apiKey.trim()}")
            }
            val bytes = body.toString().toByteArray(Charsets.UTF_8)
            conn.outputStream.use { it.write(bytes) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val responseText = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            check(code in 200..299) { "HTTP $code: ${responseText.take(180)}" }
            responseText
        } finally {
            conn.disconnect()
        }
    }

    suspend fun testConnection(settings: AiSettings): Result<String> = withContext(Dispatchers.IO) {
        val url = validateEndpoint(settings.endpoint).getOrElse { return@withContext Result.failure(it) }
        val payload = JSONObject()
            .put("model", settings.model.trim())
            .put("max_tokens", 16)
            .put("temperature", 0.0)
            .put(
                "messages",
                JSONArray().put(JSONObject().put("role", "user").put("content", "Reply strictly: OK"))
            )
        executePost(url, settings.apiKey, payload, settings.timeoutSeconds).mapCatching { raw ->
            val reply = extractAssistantContent(raw) ?: error("Empty response from endpoint.")
            "OK (${url.host}): ${reply.take(40)}"
        }
    }

    /** Sends minimized summary ONLY on explicit user action; silently falls back to [fallback] on error/timeout. */
    suspend fun askCoach(
        settings: AiSettings,
        contextJson: JSONObject,
        fallback: CoachInsight,
        language: String,
        transport: (URL, String, JSONObject, Int) -> Result<String> = ::executePost
    ): AiCoachReply = withContext(Dispatchers.IO) {
        val nowLabel = LocalTime.now().format(hhmmFmt)
        if (!settings.isConfigured) {
            return@withContext AiCoachReply(fallback.message, isAi = false, timestampHHmm = nowLabel, host = "")
        }
        val url = validateEndpoint(settings.endpoint).getOrElse {
            return@withContext AiCoachReply(fallback.message, isAi = false, timestampHHmm = nowLabel, host = "")
        }
        val langInstruction = if (language == "it") "Reply in concise natural Italian (max 2 sentences, no emojis)."
        else "Reply in concise natural English (max 2 sentences, no emojis)."
        val payload = JSONObject()
            .put("model", settings.model.trim())
            .put("max_tokens", 180)
            .put("temperature", 0.3)
            .put(
                "messages",
                JSONArray()
                    .put(
                        JSONObject().put("role", "system").put(
                            "content",
                            "You are a sober personal progress coach. Give one practical, non-medical next step based strictly on the provided JSON summary. $langInstruction"
                        )
                    )
                    .put(
                        JSONObject().put("role", "user").put("content", contextJson.toString())
                    )
            )
        val result = transport(url, settings.apiKey, payload, settings.timeoutSeconds)
        val content = result.getOrNull()?.let(::extractAssistantContent)
        if (content != null) {
            AiCoachReply(text = content.take(400), isAi = true, timestampHHmm = nowLabel, host = url.host)
        } else {
            AiCoachReply(text = fallback.message, isAi = false, timestampHHmm = nowLabel, host = url.host)
        }
    }

    /** Sends an explicit user-confirmed image + structured prompt expecting JSON output. */
    suspend fun sendVisionJsonRequest(
        settings: AiSettings,
        systemPrompt: String,
        userPrompt: String,
        base64Jpeg: String
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!settings.isConfigured) return@withContext Result.failure(IllegalStateException("AI is not configured."))
        val url = validateEndpoint(settings.endpoint).getOrElse { return@withContext Result.failure(it) }
        val userContent = JSONArray()
            .put(JSONObject().put("type", "text").put("text", userPrompt))
            .put(
                JSONObject()
                    .put("type", "image_url")
                    .put("image_url", JSONObject().put("url", "data:image/jpeg;base64,$base64Jpeg"))
            )
        val payload = JSONObject()
            .put("model", settings.model.trim())
            .put("max_tokens", 1200)
            .put("temperature", 0.2)
            .put(
                "messages",
                JSONArray()
                    .put(JSONObject().put("role", "system").put("content", systemPrompt))
                    .put(JSONObject().put("role", "user").put("content", userContent))
            )
        executePost(url, settings.apiKey, payload, settings.timeoutSeconds.coerceAtLeast(35)).mapCatching { raw ->
            extractAssistantContent(raw) ?: error("Empty response from vision endpoint.")
        }
    }

    /** Optional Socratic deep-dive sending ONLY lesson title & discipline (zero personal data). */
    suspend fun askSocraticDeepDive(
        settings: AiSettings,
        lessonTitle: String,
        discipline: String,
        language: String,
        transport: (URL, String, JSONObject, Int) -> Result<String> = ::executePost
    ): AiCoachReply = withContext(Dispatchers.IO) {
        val nowLabel = LocalTime.now().format(hhmmFmt)
        if (!settings.isConfigured) {
            return@withContext AiCoachReply("", isAi = false, timestampHHmm = nowLabel, host = "")
        }
        val url = validateEndpoint(settings.endpoint).getOrElse {
            return@withContext AiCoachReply("", isAi = false, timestampHHmm = nowLabel, host = "")
        }
        val langInstruction = if (language == "it") {
            "Reply in crisp, thoughtful Italian (max 2 short sentences, no emojis, end with one Socratic question)."
        } else {
            "Reply in crisp, thoughtful English (max 2 short sentences, no emojis, end with one Socratic question)."
        }
        val payload = JSONObject()
            .put("model", settings.model.trim())
            .put("max_tokens", 180)
            .put("temperature", 0.5)
            .put(
                "messages",
                JSONArray()
                    .put(
                        JSONObject().put("role", "system").put(
                            "content",
                            "You are a concise Socratic tutor. Offer one modern everyday example of the concept and ask one sharp question to test understanding. $langInstruction"
                        )
                    )
                    .put(
                        JSONObject().put("role", "user").put(
                            "content",
                            "Discipline: ${discipline.take(40)}\nConcept: ${lessonTitle.take(80)}"
                        )
                    )
            )
        val content = transport(url, settings.apiKey, payload, settings.timeoutSeconds)
            .getOrNull()?.let(::extractAssistantContent)
        if (content != null) {
            AiCoachReply(text = content.take(450), isAi = true, timestampHHmm = nowLabel, host = url.host)
        } else {
            AiCoachReply(text = "", isAi = false, timestampHHmm = nowLabel, host = url.host)
        }
    }
}

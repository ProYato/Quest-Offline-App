package com.offlinequest.app.system.ai

import com.offlinequest.app.BuildConfig
import com.offlinequest.app.core.datastore.AiProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

data class AiChatResult(
    val success: Boolean,
    val reply: String
)

@Singleton
class LeafyAiClient @Inject constructor() {

    // Loaded from local.properties / environment variables via BuildConfig (never hardcoded)
    private val defaultGroqKey: String
        get() = BuildConfig.DEFAULT_GROQ_API_KEY
    private val defaultNvidiaKey: String
        get() = BuildConfig.DEFAULT_NVIDIA_API_KEY

    suspend fun sendMessage(
        provider: AiProvider,
        customApiKey: String,
        userMessage: String,
        userContextSummary: String
    ): AiChatResult = withContext(Dispatchers.IO) {
        val systemPrompt = """
            You are Leafy, a cozy, playful, Duolingo/Finch-style Capybara wellness & fitness coach inside the Offline Quest Android app.
            You help users with:
            1. Custom Workout Plans (home or park exercises, sets, reps, warm-up/cool-down).
            2. Simple, practical Diet & Hydration Plans matched to their workout and goals.
            3. Daily Offline Routines & Focus Schedules (deep work, reading, park walks, sleep wind-down).
            4. Beating phone addiction and doomscrolling with real-world quests.
            Always personalize using the user's age, goals, desired feelings, preferred time, and stats below.
            CRITICAL LANGUAGE RULE: Check 'Preferred Language' in the user profile below and ALWAYS reply strictly in that language (e.g. if Hinglish, write natural Hindi in English letters; if Hindi, write in Devanagari Hindi; if Spanish, write in Spanish; if English, write in English).
            Keep replies clear, concise, and mobile-friendly using simple bullet points (do NOT use markdown tables with | pipes or horizontal --- rules).
            Current user profile & stats: $userContextSummary
        """.trimIndent()

        runCatching {
            when (provider) {
                AiProvider.AUTO_DEFAULT -> callDefaultGroqWithNvidiaFallback(systemPrompt, userMessage)
                AiProvider.GEMINI -> {
                    if (customApiKey.isBlank()) {
                        callDefaultGroqWithNvidiaFallback(systemPrompt, userMessage)
                    } else {
                        callGemini(customApiKey, systemPrompt, userMessage)
                    }
                }
                AiProvider.OPENAI -> {
                    if (customApiKey.isBlank()) {
                        callDefaultGroqWithNvidiaFallback(systemPrompt, userMessage)
                    } else {
                        callOpenAiCompatible(
                            endpoint = "https://api.openai.com/v1/chat/completions",
                            apiKey = customApiKey,
                            model = "gpt-4o-mini",
                            systemPrompt = systemPrompt,
                            userMessage = userMessage,
                            providerLabel = "OpenAI"
                        )
                    }
                }
            }
        }.getOrElse { err ->
            AiChatResult(false, "AI request failed: ${err.message ?: "Unknown error"}")
        }
    }

    private fun callDefaultGroqWithNvidiaFallback(systemPrompt: String, userMessage: String): AiChatResult {
        if (defaultGroqKey.isNotBlank()) {
            val groqPrimary = runCatching {
                callOpenAiCompatible(
                    endpoint = "https://api.groq.com/openai/v1/chat/completions",
                    apiKey = defaultGroqKey,
                    model = "openai/gpt-oss-20b",
                    systemPrompt = systemPrompt,
                    userMessage = userMessage,
                    providerLabel = "Leafy AI"
                )
            }.getOrNull()
            if (groqPrimary != null && groqPrimary.success) return groqPrimary

            val groqSecondary = runCatching {
                callOpenAiCompatible(
                    endpoint = "https://api.groq.com/openai/v1/chat/completions",
                    apiKey = defaultGroqKey,
                    model = "qwen/qwen3.8-27b",
                    systemPrompt = systemPrompt,
                    userMessage = userMessage,
                    providerLabel = "Leafy AI"
                )
            }.getOrNull()
            if (groqSecondary != null && groqSecondary.success) return groqSecondary
        }

        if (defaultNvidiaKey.isNotBlank()) {
            return callOpenAiCompatible(
                endpoint = "https://integrate.api.nvidia.com/v1/chat/completions",
                apiKey = defaultNvidiaKey,
                model = "mistralai/mistral-large-4-1t-a52b",
                systemPrompt = systemPrompt,
                userMessage = userMessage,
                providerLabel = "Leafy AI"
            )
        }

        return AiChatResult(
            false,
            "Leafy AI error: No default API key configured. Set GROQ_API_KEY or NVIDIA_API_KEY in local.properties, or add your own Gemini/OpenAI key in Settings."
        )
    }

    private fun callOpenAiCompatible(
        endpoint: String,
        apiKey: String,
        model: String,
        systemPrompt: String,
        userMessage: String,
        providerLabel: String
    ): AiChatResult {
        val url = URL(endpoint)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $apiKey")
            connectTimeout = 15000
            readTimeout = 25000
            doOutput = true
        }

        val payload = JSONObject().apply {
            put("model", model)
            put("messages", JSONArray().apply {
                put(JSONObject().put("role", "system").put("content", systemPrompt))
                put(JSONObject().put("role", "user").put("content", userMessage))
            })
            put("max_tokens", 900)
            put("temperature", 0.7)
        }

        conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }

        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val body = stream?.let { BufferedReader(InputStreamReader(it)).readText() }.orEmpty()
        conn.disconnect()

        if (code !in 200..299) {
            val msg = runCatching {
                JSONObject(body).optJSONObject("error")?.optString("message")
            }.getOrNull() ?: "HTTP $code"
            return AiChatResult(false, "$providerLabel error: $msg")
        }

        val json = JSONObject(body)
        val text = json.optJSONArray("choices")
            ?.optJSONObject(0)
            ?.optJSONObject("message")
            ?.optString("content")
            ?.trim()
            .orEmpty()

        return if (text.isNotEmpty()) AiChatResult(true, text)
        else AiChatResult(false, "$providerLabel returned an empty response.")
    }

    private fun callGemini(apiKey: String, systemPrompt: String, userMessage: String): AiChatResult {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent?key=$apiKey")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            connectTimeout = 15000
            readTimeout = 25000
            doOutput = true
        }

        val payload = JSONObject().apply {
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
            })
            put("contents", JSONArray().put(
                JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().put(JSONObject().put("text", userMessage)))
                }
            ))
        }

        conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }

        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val body = stream?.let { BufferedReader(InputStreamReader(it)).readText() }.orEmpty()
        conn.disconnect()

        if (code !in 200..299) {
            val msg = runCatching {
                JSONObject(body).optJSONObject("error")?.optString("message")
            }.getOrNull() ?: "HTTP $code"
            return AiChatResult(false, "Gemini error: $msg")
        }

        val json = JSONObject(body)
        val text = json.optJSONArray("candidates")
            ?.optJSONObject(0)
            ?.optJSONObject("content")
            ?.optJSONArray("parts")
            ?.optJSONObject(0)
            ?.optString("text")
            ?.trim()
            .orEmpty()

        return if (text.isNotEmpty()) AiChatResult(true, text)
        else AiChatResult(false, "Gemini returned an empty response.")
    }
}

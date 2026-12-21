package com.centi.app.data

import com.centi.app.model.CentiException
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Google Gemini API (generateContent). Works with a free key from Google AI Studio.
 * If Google retires this model, change DEFAULT_MODEL below.
 */
class GeminiClient(
    private val apiKey: String,
    private val model: String = DEFAULT_MODEL
) : LlmClient {

    override fun complete(systemPrompt: String, userText: String): String {
        val body = JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
            )
            put(
                "contents",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", JSONArray().put(JSONObject().put("text", userText)))
                )
            )
            put(
                "generationConfig",
                JSONObject()
                    .put("responseMimeType", "application/json")
                    .put("maxOutputTokens", MAX_TOKENS)
            )
        }

        val conn = URL("$BASE_URL/$model:generateContent").openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15_000
            conn.readTimeout = 120_000
            conn.doOutput = true
            conn.setRequestProperty("content-type", "application/json")
            conn.setRequestProperty("x-goog-api-key", apiKey)

            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (code !in 200..299) throw CentiException(friendlyError(code, text))

            val root = JSONObject(text)
            val candidates = root.optJSONArray("candidates")
            if (candidates == null || candidates.length() == 0) {
                val reason = root.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
                throw CentiException(
                    if (reason.isNotBlank()) {
                        "Google's filter blocked this text ($reason). Try pasting a smaller section."
                    } else {
                        "Google returned an empty answer. Try again."
                    }
                )
            }

            val parts = candidates.getJSONObject(0).optJSONObject("content")?.optJSONArray("parts")
            val out = StringBuilder()
            if (parts != null) {
                for (i in 0 until parts.length()) {
                    val part = parts.getJSONObject(i)
                    if (!part.optBoolean("thought", false)) out.append(part.optString("text"))
                }
            }
            return out.toString()
        } finally {
            conn.disconnect()
        }
    }

    private fun friendlyError(code: Int, body: String): String {
        val detail = try {
            JSONObject(body).getJSONObject("error").getString("message")
        } catch (e: Exception) {
            ""
        }
        return when {
            detail.contains("API key", ignoreCase = true) ->
                "Google rejected the API key. Double-check it and try again."
            code == 429 ->
                "You've hit Google's free limit for now. Wait a minute and try again, or try again tomorrow."
            code == 404 ->
                "Google says this AI model isn't available. Centi may need an update."
            code == 500 || code == 502 || code == 503 || code == 504 ->
                "Google's AI service is busy. Try again in a moment."
            detail.isNotBlank() -> "Google said: $detail"
            else -> "Google's AI service returned an error ($code)."
        }
    }

    companion object {
        const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
        const val DEFAULT_MODEL = "gemini-3.5-flash-lite"
        const val MAX_TOKENS = 8192
    }
}

package com.centi.app.data

import com.centi.app.model.CentiException
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Thin wrapper around the Anthropic Messages API. Blocking: call it off the main thread. */
class ClaudeClient(
    private val apiKey: String,
    private val model: String = DEFAULT_MODEL
) : LlmClient {

    override fun complete(systemPrompt: String, userText: String): String {
        val body = JSONObject().apply {
            put("model", model)
            put("max_tokens", MAX_TOKENS)
            put("system", systemPrompt)
            put(
                "messages",
                JSONArray().put(
                    JSONObject().put("role", "user").put("content", userText)
                )
            )
        }

        val conn = URL(ENDPOINT).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15_000
            conn.readTimeout = 120_000
            conn.doOutput = true
            conn.setRequestProperty("content-type", "application/json")
            conn.setRequestProperty("x-api-key", apiKey)
            conn.setRequestProperty("anthropic-version", "2023-06-01")

            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (code !in 200..299) throw CentiException(friendlyError(code, text))

            val content = JSONObject(text).getJSONArray("content")
            val out = StringBuilder()
            for (i in 0 until content.length()) {
                val block = content.getJSONObject(i)
                if (block.optString("type") == "text") out.append(block.optString("text"))
            }
            return out.toString()
        } finally {
            conn.disconnect()
        }
    }

    private fun friendlyError(code: Int, body: String): String = when (code) {
        401, 403 -> "The API key was rejected. Double-check it and try again."
        429 -> "Too many requests right now. Wait a minute and try again."
        500, 502, 503, 529 -> "The AI service is busy. Try again in a moment."
        else -> {
            val detail = try {
                JSONObject(body).getJSONObject("error").getString("message")
            } catch (e: Exception) {
                ""
            }
            if (detail.isNotBlank()) "The AI service said: $detail" else "The AI service returned an error ($code)."
        }
    }

    companion object {
        const val ENDPOINT = "https://api.anthropic.com/v1/messages"
        const val DEFAULT_MODEL = "claude-haiku-5-5"
        const val MAX_TOKENS = 4096
    }
}

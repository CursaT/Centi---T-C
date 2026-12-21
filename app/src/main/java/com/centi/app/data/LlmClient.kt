package com.centi.app.data

/** Anything that can answer a prompt. Blocking: call it off the main thread. */
interface LlmClient {
    fun complete(systemPrompt: String, userText: String): String
}

package com.centi.app.ui

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.centi.app.data.GeminiClient
import com.centi.app.data.LlmClient
import com.centi.app.domain.LlmPolicyAnalyzer
import com.centi.app.model.Analysis
import com.centi.app.model.CentiException
import java.util.concurrent.Executors

sealed interface Phase {
    object Input : Phase
    object Loading : Phase
    class Result(val analysis: Analysis) : Phase
}

/** Holds the screen state so it survives rotation and dark-mode switches. */
class CentiViewModel : ViewModel() {

    var inputText by mutableStateOf("")
    var phase by mutableStateOf<Phase>(Phase.Input)
    var error by mutableStateOf<String?>(null)

    private val io = Executors.newCachedThreadPool()
    private val main = Handler(Looper.getMainLooper())
    private var runId = 0

    fun analyze(apiKey: String, systemPrompt: String) {
        val text = inputText.trim()
        error = null

        if (text.isEmpty()) {
            error = "Paste some terms or a policy first."
            return
        }
        if (text.startsWith("http") && !text.contains(' ') && !text.contains('\n')) {
            error = "That's a link, and Centi can't open links yet. Open the page, copy the text, and paste it here."
            return
        }

        runId++
        val myRun = runId
        phase = Phase.Loading

        // To use Claude instead: val client: LlmClient = ClaudeClient(apiKey)
        val client: LlmClient = GeminiClient(apiKey)
        val analyzer = LlmPolicyAnalyzer(client, systemPrompt)

        io.execute {
            var analysis: Analysis? = null
            var failure: String? = null
            try {
                analysis = analyzer.analyze(text)
            } catch (e: CentiException) {
                failure = e.message
            } catch (e: Exception) {
                failure = "Something went wrong (${e.javaClass.simpleName})."
            }
            main.post {
                if (myRun != runId) return@post
                val done = analysis
                if (done != null) {
                    phase = Phase.Result(done)
                } else {
                    error = failure ?: "Unknown error"
                    phase = Phase.Input
                }
            }
        }
    }

    /** Stop waiting for the current analysis and go back to the input screen. */
    fun cancel() {
        runId++
        phase = Phase.Input
    }

    /** Back from the results, keeping the pasted text. */
    fun backToInput() {
        runId++
        phase = Phase.Input
    }

    /** Fresh start: clear everything. */
    fun scanAnother() {
        runId++
        inputText = ""
        error = null
        phase = Phase.Input
    }

    fun clearInput() {
        inputText = ""
        error = null
    }

    fun appendText(extra: String) {
        val add = extra.trim()
        if (add.isEmpty()) return
        inputText = if (inputText.isBlank()) add else inputText.trimEnd() + "\n\n" + add
    }

    override fun onCleared() {
        io.shutdownNow()
    }
}

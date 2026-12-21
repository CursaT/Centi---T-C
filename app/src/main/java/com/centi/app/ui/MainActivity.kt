package com.centi.app.ui

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import com.centi.app.data.GeminiClient
import com.centi.app.data.LlmClient
import com.centi.app.data.KeyStore
import com.centi.app.domain.LlmPolicyAnalyzer
import com.centi.app.model.Analysis
import com.centi.app.model.CentiException
import com.centi.app.model.Finding
import com.centi.app.model.Severity
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private val io: ExecutorService = Executors.newSingleThreadExecutor()

    private lateinit var keyStore: KeyStore
    private lateinit var systemPrompt: String
    private lateinit var keyInput: EditText
    private lateinit var textInput: EditText
    private lateinit var analyzeButton: Button
    private lateinit var progress: ProgressBar
    private lateinit var status: TextView
    private lateinit var results: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        keyStore = KeyStore(this)
        systemPrompt = assets.open("system_prompt.txt").bufferedReader().use { it.readText() }
        setContentView(buildUi())
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onDestroy() {
        io.shutdownNow()
        super.onDestroy()
    }

    // ---- Behavior ---------------------------------------------------------

    private fun handleIntent(incoming: Intent?) {
        if (incoming == null) return
        if (incoming.action == Intent.ACTION_SEND && incoming.type == "text/plain") {
            val shared = incoming.getStringExtra(Intent.EXTRA_TEXT)
            if (!shared.isNullOrBlank()) textInput.setText(shared)
        }
    }

    private fun analyze() {
        val key = keyInput.text.toString().trim()
        val text = textInput.text.toString()

        if (key.isEmpty()) {
            showError("Add your Google AI Studio API key first.")
            return
        }
        if (text.isBlank()) {
            showError("Paste some terms or a policy first.")
            return
        }
        val trimmed = text.trim()
        if (trimmed.startsWith("http") && !trimmed.contains(' ') && !trimmed.contains('\n')) {
            showError("That's a link, and Centi can't open links yet. Open the page, copy the text, and paste it here.")
            return
        }

        keyStore.apiKey = key
        setBusy(true)

        // To use Claude instead: val client: LlmClient = ClaudeClient(key)
        val client: LlmClient = GeminiClient(key)
        val analyzer = LlmPolicyAnalyzer(client, systemPrompt)
        io.execute {
            var analysis: Analysis? = null
            var error: String? = null
            try {
                analysis = analyzer.analyze(text)
            } catch (e: CentiException) {
                error = e.message
            } catch (e: Exception) {
                error = "Something went wrong (${e.javaClass.simpleName})."
            }
            runOnUiThread {
                if (isDestroyed) return@runOnUiThread
                setBusy(false)
                val done = analysis
                if (done != null) showAnalysis(done) else showError(error ?: "Unknown error")
            }
        }
    }

    private fun setBusy(busy: Boolean) {
        analyzeButton.isEnabled = !busy
        progress.visibility = if (busy) View.VISIBLE else View.GONE
        status.text = if (busy) "Reading the fine print\u2026" else ""
        if (busy) results.removeAllViews()
    }

    // ---- Rendering --------------------------------------------------------

    private fun buildUi(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(32))
        }

        root.addView(tv("Centi", 32f, bold = true))
        root.addView(tv("Read the fine print so you don't have to.", 15f, color = MUTED))

        keyInput = EditText(this).apply {
            hint = "Google AI Studio API key"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setSingleLine()
            setText(keyStore.apiKey)
        }
        root.addView(keyInput.spaced(20))
        root.addView(tv("Get a free key at aistudio.google.com/apikey", 12f, color = MUTED).spaced(4))

        textInput = EditText(this).apply {
            hint = "Paste terms & conditions here, or share text to Centi from another app"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 8
            maxLines = 12
            gravity = Gravity.TOP or Gravity.START
            setHorizontallyScrolling(false)
            background = rounded(Color.WHITE, LINE)
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        root.addView(textInput.spaced(12))

        analyzeButton = Button(this).apply {
            text = "Analyze"
            setOnClickListener { analyze() }
        }
        val clearButton = Button(this).apply {
            text = "Clear"
            setOnClickListener {
                textInput.setText("")
                results.removeAllViews()
                status.text = ""
            }
        }
        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(analyzeButton, LinearLayout.LayoutParams(0, WRAP, 1f))
            addView(clearButton, LinearLayout.LayoutParams(0, WRAP, 1f))
        }
        root.addView(buttonRow.spaced(8))

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            visibility = View.GONE
        }
        root.addView(progress.spaced(8))

        status = tv("", 14f, color = MUTED)
        root.addView(status.spaced(4))

        results = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(results.spaced(8))

        root.addView(
            tv(
                "Centi is an AI tool, not a lawyer. It can miss things or get things wrong, so don't treat it as legal advice. With a free Google key, Google may use what you paste to improve its products, so only paste public terms and policies.",
                12f,
                color = MUTED
            ).spaced(24)
        )

        return ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(BG)
            addView(root)
        }
    }

    private fun showAnalysis(a: Analysis) {
        results.removeAllViews()

        val (riskColor, riskWord) = severityStyle(a.riskLevel)
        val head = card(riskColor)
        head.addView(pill("$riskWord risk", riskColor))
        head.addView(tv(a.documentType, 13f, color = MUTED).spaced(8))
        head.addView(tv(a.summary, 16f).spaced(4))
        if (a.wasTruncated) {
            head.addView(
                tv("This document was very long, so only the first part was analyzed.", 12f, color = AMBER).spaced(8)
            )
        }
        results.addView(head)

        if (a.findings.isEmpty()) {
            val none = card()
            none.addView(tv("No major red flags found.", 15f))
            results.addView(none)
        }
        for (f in a.findings) results.addView(findingCard(f))
        if (a.goodNews.isNotEmpty()) results.addView(listCard("Good news", a.goodNews, GREEN))
        if (a.unclear.isNotEmpty()) results.addView(listCard("Unclear or vague", a.unclear, AMBER))
    }

    private fun showError(message: String) {
        results.removeAllViews()
        val c = card(RED)
        c.addView(tv(message, 15f, color = RED))
        results.addView(c)
    }

    private fun findingCard(f: Finding): View {
        val (color, word) = severityStyle(f.severity)
        val c = card(color)
        c.addView(tv("${word.uppercase()}  \u00B7  ${f.category}", 12f, bold = true, color = color))
        c.addView(tv(f.title, 17f, bold = true).spaced(4))
        if (f.quote.isNotBlank()) {
            c.addView(tv("\u201C${f.quote}\u201D", 14f, italic = true, color = MUTED).spaced(8))
            val ok = f.quoteVerified
            val note = if (ok) "\u2713 Found in the text you pasted" else "\u26A0 Couldn't match this quote to your text. Double-check it."
            c.addView(tv(note, 12f, color = if (ok) GREEN else AMBER).spaced(2))
        }
        c.addView(tv(f.explanation, 14f).spaced(8))
        if (f.action.isNotBlank()) {
            c.addView(tv("What you can do: ${f.action}", 14f, bold = true).spaced(8))
        }
        return c
    }

    private fun listCard(title: String, items: List<String>, color: Int): View {
        val c = card(color)
        c.addView(tv(title, 15f, bold = true, color = color))
        for (item in items) c.addView(tv("\u2022 $item", 14f).spaced(4))
        return c
    }

    private fun severityStyle(s: Severity): Pair<Int, String> = when (s) {
        Severity.HIGH -> Pair(RED, "High")
        Severity.MEDIUM -> Pair(AMBER, "Medium")
        Severity.LOW -> Pair(GREEN, "Low")
    }

    // ---- Small view helpers ----------------------------------------------

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun <T : View> T.spaced(topDp: Int): T {
        layoutParams = LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(topDp) }
        return this
    }

    private fun tv(
        text: String,
        sp: Float,
        bold: Boolean = false,
        italic: Boolean = false,
        color: Int = INK
    ): TextView = TextView(this).apply {
        this.text = text
        textSize = sp
        setTextColor(color)
        setTypeface(
            null,
            when {
                bold && italic -> Typeface.BOLD_ITALIC
                bold -> Typeface.BOLD
                italic -> Typeface.ITALIC
                else -> Typeface.NORMAL
            }
        )
        setLineSpacing(0f, 1.1f)
    }

    private fun rounded(fill: Int, stroke: Int, radiusDp: Int = 12): GradientDrawable =
        GradientDrawable().apply {
            setColor(fill)
            cornerRadius = dp(radiusDp).toFloat()
            setStroke(dp(1), stroke)
        }

    private fun card(stroke: Int = LINE): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(14), dp(12), dp(14), dp(12))
        background = rounded(Color.WHITE, stroke)
        layoutParams = LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(10) }
    }

    private fun pill(text: String, color: Int): TextView = TextView(this).apply {
        this.text = text
        textSize = 13f
        setTextColor(Color.WHITE)
        setTypeface(null, Typeface.BOLD)
        setPadding(dp(12), dp(4), dp(12), dp(4))
        background = rounded(color, color, 50)
        layoutParams = LinearLayout.LayoutParams(WRAP, WRAP)
    }

    companion object {
        private val BG = Color.parseColor("#F6F5F2")
        private val INK = Color.parseColor("#1B1B1F")
        private val MUTED = Color.parseColor("#6B6B76")
        private val LINE = Color.parseColor("#DDDAD2")
        private val RED = Color.parseColor("#C0392B")
        private val AMBER = Color.parseColor("#B9770E")
        private val GREEN = Color.parseColor("#1E8449")
        private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
        private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
    }
}

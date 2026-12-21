package com.centi.app.data

import com.centi.app.model.Analysis
import com.centi.app.model.CentiException
import com.centi.app.model.Risk
import com.centi.app.model.RedFlag
import com.centi.app.model.Severity
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Turns the model's JSON reply into app models. Tolerates code fences and stray text around the JSON. */
object ResultParser {

    private const val MALFORMED = "Couldn't read the analysis. Try again."

    fun parse(raw: String): Analysis {
        val obj = try {
            JSONObject(extractJson(raw))
        } catch (e: JSONException) {
            throw CentiException(MALFORMED)
        }

        if (!obj.optBoolean("is_policy", true)) {
            throw CentiException(
                obj.optString("headline").ifBlank { "That doesn't look like terms or a policy." }
            )
        }

        val headline = obj.optString("headline").trim()
        if (headline.isEmpty() && !obj.has("red_flags")) throw CentiException(MALFORMED)

        val flags = obj.optJSONArray("red_flags").objects().map { f ->
            RedFlag(
                category = f.optString("category").ifBlank { "Other" },
                severity = Severity.from(f.optString("severity")),
                clauseSummary = f.optString("clause_summary").trim(),
                exactQuote = f.optString("exact_quote").trim()
            )
        }.filter { it.clauseSummary.isNotEmpty() }
            .sortedBy { it.severity.ordinal }

        return Analysis(
            overallRisk = Risk.from(obj.optString("overall_risk")),
            headline = headline.ifEmpty { "Here's what Centi found." },
            tldr = obj.optJSONArray("tldr").strings(),
            redFlags = flags
        )
    }

    /** Strips ```json fences, then keeps everything from the first { to the last }. */
    private fun extractJson(raw: String): String {
        val cleaned = raw.replace(Regex("```[a-zA-Z]*"), "").trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        if (start < 0 || end <= start) throw CentiException(MALFORMED)
        return cleaned.substring(start, end + 1)
    }

    private fun JSONArray?.objects(): List<JSONObject> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { optJSONObject(it) }
    }

    private fun JSONArray?.strings(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).map { optString(it).trim() }.filter { it.isNotEmpty() }
    }
}

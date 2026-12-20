package com.centi.app.data

import com.centi.app.model.Analysis
import com.centi.app.model.CentiException
import com.centi.app.model.Finding
import com.centi.app.model.Severity
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Turns the model's JSON reply into app models. Tolerates stray text or code fences around the JSON. */
object ResultParser {

    fun parse(raw: String): Analysis {
        val obj = try {
            JSONObject(extractJson(raw))
        } catch (e: JSONException) {
            throw CentiException("Couldn't read the analysis. Try again.")
        }

        if (!obj.optBoolean("is_policy", true)) {
            throw CentiException(
                obj.optString("summary").ifBlank { "That doesn't look like terms or a policy." }
            )
        }

        val findings = obj.optJSONArray("findings").objects().map { f ->
            Finding(
                category = f.optString("category", "Other"),
                severity = Severity.from(f.optString("severity")),
                title = f.optString("title"),
                quote = f.optString("quote"),
                explanation = f.optString("explanation"),
                action = f.optString("what_you_can_do")
            )
        }.sortedBy { it.severity.ordinal }

        return Analysis(
            documentType = obj.optString("document_type", "Terms"),
            riskLevel = Severity.from(obj.optString("risk_level")),
            summary = obj.optString("summary"),
            findings = findings,
            goodNews = obj.optJSONArray("good_news").strings(),
            unclear = obj.optJSONArray("unclear").strings()
        )
    }

    private fun extractJson(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) throw CentiException("Couldn't read the analysis. Try again.")
        return raw.substring(start, end + 1)
    }

    private fun JSONArray?.objects(): List<JSONObject> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { optJSONObject(it) }
    }

    private fun JSONArray?.strings(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).map { optString(it) }.filter { it.isNotBlank() }
    }
}

package com.centi.app.model

enum class Severity {
    HIGH, MEDIUM, LOW;

    companion object {
        fun from(value: String?): Severity = when (value?.trim()?.lowercase()) {
            "high" -> HIGH
            "medium" -> MEDIUM
            else -> LOW
        }
    }
}

data class Finding(
    val category: String,
    val severity: Severity,
    val title: String,
    val quote: String,
    val explanation: String,
    val action: String,
    val quoteVerified: Boolean = false
)

data class Analysis(
    val documentType: String,
    val riskLevel: Severity,
    val summary: String,
    val findings: List<Finding>,
    val goodNews: List<String>,
    val unclear: List<String>,
    val wasTruncated: Boolean = false
)

/** An error whose message is safe to show to the person using the app. */
class CentiException(message: String) : Exception(message)

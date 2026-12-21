package com.centi.app.model

enum class Risk {
    GREEN, YELLOW, RED;

    companion object {
        /** Anything unrecognized is treated as YELLOW, never as "safe". */
        fun from(value: String?): Risk = when (value?.trim()?.uppercase()) {
            "GREEN" -> GREEN
            "RED" -> RED
            else -> YELLOW
        }
    }
}

enum class Severity {
    HIGH, MEDIUM, LOW;

    companion object {
        fun from(value: String?): Severity = when (value?.trim()?.uppercase()) {
            "HIGH" -> HIGH
            "LOW" -> LOW
            else -> MEDIUM
        }
    }
}

data class RedFlag(
    val category: String,
    val severity: Severity,
    val clauseSummary: String,
    val exactQuote: String,
    val quoteVerified: Boolean = false
)

data class Analysis(
    val overallRisk: Risk,
    val headline: String,
    val tldr: List<String>,
    val redFlags: List<RedFlag>,
    val wasTruncated: Boolean = false
)

/** An error whose message is safe to show to the person using the app. */
class CentiException(message: String) : Exception(message)

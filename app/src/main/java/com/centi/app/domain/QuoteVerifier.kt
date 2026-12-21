package com.centi.app.domain

import com.centi.app.model.RedFlag

/**
 * Checks that each quote the AI gave really appears in the text that was scanned.
 * This is Centi's guard against made-up findings.
 */
object QuoteVerifier {

    fun verify(source: String, flags: List<RedFlag>): List<RedFlag> {
        val haystack = normalize(source)
        return flags.map { f ->
            // Allow quotes with "..." by checking each piece on its own.
            val parts = normalize(f.exactQuote)
                .split("...", "\u2026")
                .map { it.trim(' ', '.', '"') }
                .filter { it.length >= 8 }
            f.copy(quoteVerified = parts.isNotEmpty() && parts.all { haystack.contains(it) })
        }
    }

    private fun normalize(s: String): String =
        s.lowercase()
            .replace('\u2018', '\'')
            .replace('\u2019', '\'')
            .replace('\u201C', '"')
            .replace('\u201D', '"')
            .replace(Regex("\\s+"), " ")
            .trim()
}

package com.gokova.deutschquest.core.ai.gemini

/** A non-breaking space keeps a gap's number and its line together. */
private const val BLANK_LINE = "\u00A0________"

/** Spaces and tabs, plus the non-breaking space of an already uniform gap. */
private const val S = """[ \t\u00A0]*"""

/** An optional line before, the bracketed number, then any lines or dots after. */
private val GAP = Regex("""(?:_{2,}$S)?[(\[]$S(\d+)$S[)\]](?:$S(?:_{2,}|\.{3,}|…))*""")

/**
 * Writes every gap of a cloze paragraph as "(n) ________", however the tutor wrote it: round or
 * square brackets, with or without a line. Only the first occurrence of each number in [itemIds]
 * is a gap, so a matching number in the word bank below the paragraph stays as written.
 */
internal fun String.withUniformGaps(itemIds: Set<String>): String {
    val openIds = itemIds.toMutableSet()
    return GAP.replace(this) { match ->
        val number = match.groupValues[1]
        if (!openIds.remove(number)) {
            match.value
        } else {
            val next = getOrNull(match.range.last + 1)
            val space = if (next?.isLetterOrDigit() == true) " " else ""
            "($number)$BLANK_LINE$space"
        }
    }
}

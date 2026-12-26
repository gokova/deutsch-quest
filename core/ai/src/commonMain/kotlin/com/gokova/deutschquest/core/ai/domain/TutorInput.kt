package com.gokova.deutschquest.core.ai.domain

/** Longest single value (a topic, a focus, a target word) sent to or taken from the tutor. */
const val MAX_VALUE_CHARS = 80

private val LINE_AND_CONTROL_CHARS = Regex("[\\s\\u0000-\\u001F\\u007F-\\u009F\\u2028\\u2029]+")

/** One trimmed line of at most [MAX_VALUE_CHARS], so a value cannot add its own instructions. */
internal fun String.toSingleLine(): String =
    replace(LINE_AND_CONTROL_CHARS, " ").trim().take(MAX_VALUE_CHARS)

/** Every value as one line, without the empty ones. */
internal fun List<String>.toSingleLines(): List<String> =
    map { it.toSingleLine() }.filter { it.isNotEmpty() }

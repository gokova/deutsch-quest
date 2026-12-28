package com.gokova.deutschquest.feature.practice.domain.model

/** How and when the app was opened, for the next Session row (E01-REQ-51). */
data class AppOpen(
    val kind: OpenKind,
    val atMillis: Long,
)

/** Stored by name. */
enum class OpenKind { COLD, WARM }

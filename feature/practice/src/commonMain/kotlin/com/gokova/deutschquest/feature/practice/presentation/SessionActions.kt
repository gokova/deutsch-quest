package com.gokova.deutschquest.feature.practice.presentation

/**
 * Hoisted callbacks for the stateless [SessionContent] (keeps the ViewModel out of the UI tree).
 */
data class SessionActions(
    val onSend: (String) -> Unit,
    val onRetryOpen: () -> Unit,
)

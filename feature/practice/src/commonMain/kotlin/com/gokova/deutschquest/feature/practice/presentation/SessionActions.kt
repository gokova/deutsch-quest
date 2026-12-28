package com.gokova.deutschquest.feature.practice.presentation

/**
 * Hoisted callbacks for the stateless [SessionContent] (keeps the ViewModel out of the UI tree).
 */
data class SessionActions(
    val onSend: (String) -> Unit,
    val onRetry: () -> Unit,
    val keepPractising: KeepPractisingActions = KeepPractisingActions(),
    val onCheckKey: () -> Unit = {},
)

/** The summary card's four next steps (E01-REQ-39 to 42). */
data class KeepPractisingActions(
    val onRepeat: () -> Unit = {},
    val onHarder: () -> Unit = {},
    val onNewTopic: () -> Unit = {},
    val onOtherExercise: () -> Unit = {},
)

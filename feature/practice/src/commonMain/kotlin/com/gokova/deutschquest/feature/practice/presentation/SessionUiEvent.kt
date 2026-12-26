package com.gokova.deutschquest.feature.practice.presentation

/** One-time events (never state), each shown as a snackbar. */
sealed interface SessionUiEvent {
    data object ShowGenericFailure : SessionUiEvent

    /** Starting this session moved an active one to Left (E01-REQ-37). */
    data object ShowSavedToRecent : SessionUiEvent
}

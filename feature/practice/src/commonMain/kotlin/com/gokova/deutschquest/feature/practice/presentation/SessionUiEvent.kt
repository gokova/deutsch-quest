package com.gokova.deutschquest.feature.practice.presentation

/** One-time events (never state), each shown as a snackbar. */
sealed interface SessionUiEvent {
    /** The tutor's reply could not be saved (E01-REQ-50). */
    data object ShowSaveFailed : SessionUiEvent

    /** Starting this session moved an active one to Left (E01-REQ-37). */
    data object ShowSavedToRecent : SessionUiEvent
}

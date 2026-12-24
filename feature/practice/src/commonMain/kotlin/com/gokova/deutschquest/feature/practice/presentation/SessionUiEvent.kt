package com.gokova.deutschquest.feature.practice.presentation

/** One-time events (never state): AD-27 ships one generic failure snackbar. */
sealed interface SessionUiEvent {
    data object ShowGenericFailure : SessionUiEvent
}

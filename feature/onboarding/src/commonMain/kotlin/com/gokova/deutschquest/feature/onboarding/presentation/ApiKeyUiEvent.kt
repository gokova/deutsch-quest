package com.gokova.deutschquest.feature.onboarding.presentation

sealed interface ApiKeyUiEvent {
    /** The typed key was stored; the screen leads on to Practice. */
    data object KeySaved : ApiKeyUiEvent
}

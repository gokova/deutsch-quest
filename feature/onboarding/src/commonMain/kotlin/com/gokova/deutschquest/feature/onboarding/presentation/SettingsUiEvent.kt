package com.gokova.deutschquest.feature.onboarding.presentation

/** One-time events emitted by [SettingsViewModel]. */
sealed interface SettingsUiEvent {
    /** Writing a setting or removing the stored key failed; shown as a snackbar. */
    data object UpdateFailed : SettingsUiEvent
}

package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.runtime.Immutable

@Immutable
data class OnboardingDoneUiState(
    val isSaving: Boolean = false,
    val saveFailed: Boolean = false,
)

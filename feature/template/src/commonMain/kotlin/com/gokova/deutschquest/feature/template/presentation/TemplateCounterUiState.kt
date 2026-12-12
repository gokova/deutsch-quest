package com.gokova.deutschquest.feature.template.presentation

import androidx.compose.runtime.Immutable

@Immutable
sealed interface TemplateCounterUiState {
    data object Loading : TemplateCounterUiState

    data class Content(
        val count: Int,
        val isResetEnabled: Boolean = count > 0,
    ) : TemplateCounterUiState

    data class Error(
        val message: String,
    ) : TemplateCounterUiState
}

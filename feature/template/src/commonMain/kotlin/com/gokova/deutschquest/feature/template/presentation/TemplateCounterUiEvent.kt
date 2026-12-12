package com.gokova.deutschquest.feature.template.presentation

sealed interface TemplateCounterUiEvent {
    data class ShowSnackbar(
        val message: String,
    ) : TemplateCounterUiEvent
}

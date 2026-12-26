package com.gokova.deutschquest.feature.practice.presentation

import com.gokova.deutschquest.core.ai.domain.SessionOptions

sealed interface SetupUiState {
    data object Loading : SetupUiState

    /**
     * A null focus or topic in [options] is "Tutor picks". A non-null custom text means the
     * row's Custom chip is selected and its field is open.
     */
    data class Content(
        val options: SessionOptions,
        val focusChips: List<String>,
        val topicChips: List<String>,
        val customFocus: String? = null,
        val customTopic: String? = null,
    ) : SetupUiState {
        /** The options Start uses; an empty custom field means "Tutor picks". */
        fun chosenOptions(): SessionOptions =
            options.copy(
                focus = customFocus?.let { it.trim().ifEmpty { null } } ?: options.focus,
                topic = customTopic?.let { it.trim().ifEmpty { null } } ?: options.topic,
            )
    }
}

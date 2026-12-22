package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.runtime.Immutable

@Immutable
sealed interface ApiKeyUiState {
    data object Loading : ApiKeyUiState

    /** [maskedKey] is the stored key in masked form, or null while no key is stored. */
    data class Content(
        val input: String,
        val maskedKey: String?,
        val isSaving: Boolean = false,
        val saveFailed: Boolean = false,
    ) : ApiKeyUiState {
        val canSave: Boolean = input.isNotBlank() && !isSaving

        /** Never prints the typed key (INV-7). */
        override fun toString(): String =
            "Content(maskedKey=$maskedKey, isSaving=$isSaving, saveFailed=$saveFailed)"
    }
}

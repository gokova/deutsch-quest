package com.gokova.deutschquest.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveMaskedApiKeyUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Decides once at launch which screen opens first, from "is a key stored?". */
class StartViewModel(
    observeMaskedApiKey: ObserveMaskedApiKeyUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<StartUiState>(StartUiState.Loading)
    val uiState: StateFlow<StartUiState> = _uiState

    init {
        viewModelScope.launch {
            val hasKey =
                try {
                    observeMaskedApiKey().first() != null
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (@Suppress("TooGenericExceptionCaught") _: Exception) {
                    false
                }
            _uiState.value = StartUiState.Ready(needsKey = !hasKey)
        }
    }
}

sealed interface StartUiState {
    data object Loading : StartUiState

    data class Ready(
        val needsKey: Boolean,
    ) : StartUiState
}

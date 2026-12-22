package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveMaskedApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SaveApiKeyUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ApiKeyViewModel(
    observeMaskedApiKey: ObserveMaskedApiKeyUseCase,
    private val saveApiKey: SaveApiKeyUseCase,
) : ViewModel() {
    private val input = MutableStateFlow("")
    private val saving = MutableStateFlow(false)
    private val saveFailed = MutableStateFlow(false)
    private val _events = Channel<ApiKeyUiEvent>(Channel.BUFFERED)
    val events: Flow<ApiKeyUiEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<ApiKeyUiState> =
        combine(observeMaskedApiKey(), input, saving, saveFailed) { masked, typed, busy, failed ->
            ApiKeyUiState.Content(
                input = typed,
                maskedKey = masked?.display,
                isSaving = busy,
                saveFailed = failed,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ApiKeyUiState.Loading,
        )

    fun onInputChange(value: String) {
        input.value = value
        saveFailed.value = false
    }

    fun onSave() {
        val typed = input.value
        if (typed.isBlank() || saving.value) return
        saving.value = true
        saveFailed.value = false
        viewModelScope.launch {
            try {
                saveApiKey(typed)
                var stillMatches = false
                // Keep anything the user typed while the save was in flight.
                input.update { current ->
                    if (current == typed) {
                        stillMatches = true
                        ""
                    } else {
                        current
                    }
                }
                if (stillMatches) _events.send(ApiKeyUiEvent.KeySaved)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (@Suppress("TooGenericExceptionCaught") _: Exception) {
                saveFailed.value = true
            } finally {
                saving.value = false
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

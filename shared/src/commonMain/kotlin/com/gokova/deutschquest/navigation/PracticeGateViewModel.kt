package com.gokova.deutschquest.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveMaskedApiKeyUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Whether a key is currently stored, observed live so Practice's tile tap always reflects the
 * latest state (for example after Settings' Remove row clears the key while the app keeps
 * running). Starts in [PracticeGateUiState.Loading] until the first emission arrives so an
 * early tile tap never flashes BYOK while a stored key is still loading. Uses
 * [SharingStarted.Eagerly] so key changes in Settings or ApiKeyRoute are never missed while
 * Practice is stopped on the back stack.
 */
class PracticeGateViewModel(
    observeMaskedApiKey: ObserveMaskedApiKeyUseCase,
) : ViewModel() {
    val uiState: StateFlow<PracticeGateUiState> =
        observeMaskedApiKey()
            .map<_, PracticeGateUiState> { PracticeGateUiState.Ready(hasKey = it != null) }
            .catch { thrown ->
                if (thrown is CancellationException) throw thrown
                emit(PracticeGateUiState.Ready(hasKey = false))
            }.stateIn(viewModelScope, SharingStarted.Eagerly, PracticeGateUiState.Loading)
}

sealed interface PracticeGateUiState {
    data object Loading : PracticeGateUiState

    data class Ready(
        val hasKey: Boolean,
    ) : PracticeGateUiState
}

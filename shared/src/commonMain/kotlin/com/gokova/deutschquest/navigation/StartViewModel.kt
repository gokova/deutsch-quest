package com.gokova.deutschquest.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveOnboardingDoneUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Decides once at launch which screen opens first, from the onboarding-done flag. */
class StartViewModel(
    private val observeOnboardingDone: ObserveOnboardingDoneUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<StartUiState>(StartUiState.Loading)
    val uiState: StateFlow<StartUiState> = _uiState

    init {
        viewModelScope.launch {
            val onboardingDone =
                try {
                    observeOnboardingDone().first()
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (@Suppress("TooGenericExceptionCaught") _: Exception) {
                    false
                }
            _uiState.value = StartUiState.Ready(needsOnboarding = !onboardingDone)
        }
    }
}

sealed interface StartUiState {
    data object Loading : StartUiState

    data class Ready(
        val needsOnboarding: Boolean,
    ) : StartUiState
}

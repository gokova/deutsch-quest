package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SetOnboardingDoneUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Onboarding step 3: stores the onboarding-done flag, then lets the screen open Practice. */
class OnboardingDoneViewModel(
    private val setOnboardingDone: SetOnboardingDoneUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingDoneUiState())
    val uiState: StateFlow<OnboardingDoneUiState> = _uiState.asStateFlow()

    private val _events = Channel<Unit>(Channel.BUFFERED)
    val events: Flow<Unit> = _events.receiveAsFlow()

    fun onDoneTapped() {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true, saveFailed = false) }
        viewModelScope.launch {
            try {
                setOnboardingDone(true)
                _events.send(Unit)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (@Suppress("TooGenericExceptionCaught") _: Exception) {
                _uiState.update { it.copy(saveFailed = true) }
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }
}

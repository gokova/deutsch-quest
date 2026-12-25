package com.gokova.deutschquest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveThemeUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** The stored theme preference, observed live so `App()` can follow a change made in Settings
 * without routing a raw repository into a composable. Starts in [ThemeUiState.Loading] until
 * DataStore emits so a pinned Dark/Light preference never flashes System on launch. */
class ThemeViewModel(
    observeTheme: ObserveThemeUseCase,
) : ViewModel() {
    val uiState: StateFlow<ThemeUiState> =
        observeTheme()
            .map<ThemePreference, ThemeUiState> { ThemeUiState.Ready(it) }
            .catch { thrown ->
                if (thrown is CancellationException) throw thrown
                emit(ThemeUiState.Ready(ThemePreference.SYSTEM))
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = ThemeUiState.Loading,
            )
}

sealed interface ThemeUiState {
    data object Loading : ThemeUiState

    data class Ready(
        val preference: ThemePreference,
    ) : ThemeUiState
}

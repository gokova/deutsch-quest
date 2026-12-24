package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokova.deutschquest.feature.onboarding.AppVersion
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveMaskedApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveThemeUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveTutorLanguageUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.RemoveApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SetThemeUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SetTutorLanguageUseCase
import com.gokova.deutschquest.feature.onboarding.opensAppLocaleSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    observeMaskedApiKey: ObserveMaskedApiKeyUseCase,
    private val removeApiKey: RemoveApiKeyUseCase,
    observeTheme: ObserveThemeUseCase,
    private val setTheme: SetThemeUseCase,
    observeTutorLanguage: ObserveTutorLanguageUseCase,
    private val setTutorLanguage: SetTutorLanguageUseCase,
) : ViewModel() {
    private val showingRemoveConfirm = MutableStateFlow(false)
    private val _events = Channel<SettingsUiEvent>(Channel.BUFFERED)
    val events: Flow<SettingsUiEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<SettingsUiState> =
        combine(
            observeMaskedApiKey(),
            observeTheme(),
            observeTutorLanguage(),
            showingRemoveConfirm,
        ) { masked, theme, tutorLanguage, removeConfirm ->
            SettingsUiState(
                tutorLanguage = tutorLanguage,
                theme = theme,
                maskedKey = masked?.display,
                showingRemoveConfirm = removeConfirm,
                showsInterfaceLanguageRow = opensAppLocaleSettings(),
                versionName = AppVersion.VERSION_NAME,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SettingsUiState(showsInterfaceLanguageRow = opensAppLocaleSettings()),
        )

    fun onThemeSelected(preference: ThemePreference) = launchSafely { setTheme(preference) }

    fun onTutorLanguageSelected(language: AppLanguage) =
        launchSafely { setTutorLanguage(language) }

    fun onRemoveTapped() {
        showingRemoveConfirm.value = true
    }

    fun onRemoveCancelled() {
        showingRemoveConfirm.value = false
    }

    fun onRemoveConfirmed() {
        showingRemoveConfirm.value = false
        launchSafely { removeApiKey() }
    }

    private fun launchSafely(block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (@Suppress("TooGenericExceptionCaught") _: Exception) {
                _events.send(SettingsUiEvent.UpdateFailed)
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveTutorLanguageUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SetTutorLanguageUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Onboarding step 1: the tutor-language preset. Reads/writes the same store Settings' own
 * tutor-language row uses, so a change here is immediately visible in Settings and vice versa.
 */
class OnboardingLanguagesViewModel(
    observeTutorLanguage: ObserveTutorLanguageUseCase,
    private val setTutorLanguage: SetTutorLanguageUseCase,
) : ViewModel() {
    val tutorLanguage: StateFlow<AppLanguage> =
        observeTutorLanguage().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = AppLanguage.ENGLISH,
        )

    fun onTutorLanguageSelected(language: AppLanguage) {
        viewModelScope.launch {
            try {
                setTutorLanguage(language)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (@Suppress("TooGenericExceptionCaught") _: Exception) {
                // Keep onboarding usable if persisting the preference fails.
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

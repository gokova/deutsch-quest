package com.gokova.deutschquest.feature.onboarding.presentation

import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveMaskedApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveThemeUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveTutorLanguageUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.RemoveApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SetThemeUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SetTutorLanguageUseCase
import com.gokova.deutschquest.feature.onboarding.fake.FakeApiKeyRepository
import com.gokova.deutschquest.feature.onboarding.fake.FakeSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Covers onboarding step 1's tutor-language preset (pass 6): defaults to English, a selection
 * writes through [com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository]
 * (the same store Settings' own tutor-language row uses), so it's visible there too.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingLanguagesViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModelWith(settings: FakeSettingsRepository) =
        OnboardingLanguagesViewModel(
            observeTutorLanguage = ObserveTutorLanguageUseCase(settings),
            setTutorLanguage = SetTutorLanguageUseCase(settings),
        )

    @Test
    fun defaultsToEnglish() =
        runTest(dispatcher) {
            val viewModel = viewModelWith(FakeSettingsRepository())
            val collect = launch { viewModel.tutorLanguage.collect {} }
            advanceUntilIdle()

            assertEquals(AppLanguage.ENGLISH, viewModel.tutorLanguage.value)
            collect.cancel()
        }

    @Test
    fun selectingGerman_updatesTheExposedSelection() =
        runTest(dispatcher) {
            val viewModel = viewModelWith(FakeSettingsRepository())
            val collect = launch { viewModel.tutorLanguage.collect {} }
            advanceUntilIdle()

            viewModel.onTutorLanguageSelected(AppLanguage.GERMAN)
            advanceUntilIdle()

            assertEquals(AppLanguage.GERMAN, viewModel.tutorLanguage.value)
            collect.cancel()
        }

    @Test
    fun selectingTurkish_isVisibleFromSettingsToo() =
        runTest(dispatcher) {
            val settings = FakeSettingsRepository()
            val onboardingViewModel = viewModelWith(settings)
            val settingsViewModel =
                SettingsViewModel(
                    observeMaskedApiKey = ObserveMaskedApiKeyUseCase(FakeApiKeyRepository()),
                    removeApiKey = RemoveApiKeyUseCase(FakeApiKeyRepository()),
                    observeTheme = ObserveThemeUseCase(settings),
                    setTheme = SetThemeUseCase(settings),
                    observeTutorLanguage = ObserveTutorLanguageUseCase(settings),
                    setTutorLanguage = SetTutorLanguageUseCase(settings),
                )
            val collectOnboarding = launch { onboardingViewModel.tutorLanguage.collect {} }
            val collectSettings = launch { settingsViewModel.uiState.collect {} }
            advanceUntilIdle()

            onboardingViewModel.onTutorLanguageSelected(AppLanguage.TURKISH)
            advanceUntilIdle()

            assertEquals(AppLanguage.TURKISH, settingsViewModel.uiState.value.tutorLanguage)
            collectOnboarding.cancel()
            collectSettings.cancel()
        }
}

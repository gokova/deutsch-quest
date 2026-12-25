package com.gokova.deutschquest.navigation

import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveOnboardingDoneUseCase
import com.gokova.deutschquest.navigation.fake.FakeSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class StartViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun onboardingNotDone_startsOnOnboarding() =
        runTest(dispatcher) {
            val viewModel =
                StartViewModel(
                    ObserveOnboardingDoneUseCase(FakeSettingsRepository(onboardingDone = false)),
                )
            assertEquals(StartUiState.Loading, viewModel.uiState.value)

            advanceUntilIdle()

            assertEquals(StartUiState.Ready(needsOnboarding = true), viewModel.uiState.value)
        }

    @Test
    fun onboardingDone_startsOnPractice() =
        runTest(dispatcher) {
            val viewModel =
                StartViewModel(
                    ObserveOnboardingDoneUseCase(FakeSettingsRepository(onboardingDone = true)),
                )

            advanceUntilIdle()

            assertEquals(StartUiState.Ready(needsOnboarding = false), viewModel.uiState.value)
        }

    @Test
    fun unreadableSettings_fallsBackToOnboarding() =
        runTest(dispatcher) {
            val failingRepository =
                object : SettingsRepository by FakeSettingsRepository() {
                    override fun observeOnboardingDone() =
                        flow<Boolean> { throw IllegalStateException("settings unavailable") }
                }
            val viewModel = StartViewModel(ObserveOnboardingDoneUseCase(failingRepository))

            advanceUntilIdle()

            assertEquals(StartUiState.Ready(needsOnboarding = true), viewModel.uiState.value)
        }
}

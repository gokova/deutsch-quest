package com.gokova.deutschquest

import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveThemeUseCase
import com.gokova.deutschquest.navigation.fake.FakeSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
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
class ThemeViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun startsInLoading_thenEmitsStoredThemePreferenceAndLiveUpdates() =
        runTest(dispatcher) {
            val sharedTheme = MutableSharedFlow<ThemePreference>()
            val repository =
                object : SettingsRepository by FakeSettingsRepository() {
                    override fun observeTheme(): Flow<ThemePreference> = sharedTheme
                }
            val viewModel = ThemeViewModel(ObserveThemeUseCase(repository))
            assertEquals(ThemeUiState.Loading, viewModel.uiState.value)

            advanceUntilIdle()
            sharedTheme.emit(ThemePreference.DARK)
            advanceUntilIdle()
            assertEquals(ThemeUiState.Ready(ThemePreference.DARK), viewModel.uiState.value)

            sharedTheme.emit(ThemePreference.LIGHT)
            advanceUntilIdle()
            assertEquals(ThemeUiState.Ready(ThemePreference.LIGHT), viewModel.uiState.value)
        }

    @Test
    fun upstreamFailure_fallsBackToSystemTheme() =
        runTest(dispatcher) {
            val failingRepository =
                object : SettingsRepository by FakeSettingsRepository() {
                    override fun observeTheme() =
                        flow<ThemePreference> { throw IllegalStateException("datastore corrupt") }
                }
            val viewModel = ThemeViewModel(ObserveThemeUseCase(failingRepository))

            advanceUntilIdle()

            assertEquals(ThemeUiState.Ready(ThemePreference.SYSTEM), viewModel.uiState.value)
        }
}

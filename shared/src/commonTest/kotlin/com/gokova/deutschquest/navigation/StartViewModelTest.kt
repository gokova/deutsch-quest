package com.gokova.deutschquest.navigation

import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveMaskedApiKeyUseCase
import com.gokova.deutschquest.navigation.fake.FakeApiKeyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
    fun noStoredKey_startsOnTheKeyScreen() =
        runTest(dispatcher) {
            val viewModel = viewModelWith(storedKey = null)
            assertEquals(StartUiState.Loading, viewModel.uiState.value)

            advanceUntilIdle()

            assertEquals(StartUiState.Ready(needsKey = true), viewModel.uiState.value)
        }

    @Test
    fun storedKey_startsOnPractice() =
        runTest(dispatcher) {
            val viewModel = viewModelWith(storedKey = "abc123-stored-key")

            advanceUntilIdle()

            assertEquals(StartUiState.Ready(needsKey = false), viewModel.uiState.value)
        }

    @Test
    fun unreadableStore_fallsBackToTheKeyScreen() =
        runTest(dispatcher) {
            val viewModel =
                StartViewModel(ObserveMaskedApiKeyUseCase(FakeApiKeyRepository(failOnRead = true)))

            advanceUntilIdle()

            assertEquals(StartUiState.Ready(needsKey = true), viewModel.uiState.value)
        }

    private fun viewModelWith(storedKey: String?) =
        StartViewModel(ObserveMaskedApiKeyUseCase(FakeApiKeyRepository(storedKey)))
}

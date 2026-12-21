package com.gokova.deutschquest.feature.onboarding.presentation

import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveMaskedApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SaveApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.fake.FakeApiKeyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ApiKeyViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun firstLaunch_showsEmptyFormWithSaveDisabled() =
        runTest(dispatcher) {
            val viewModel = viewModelWith(FakeApiKeyRepository())
            val collect = launch { viewModel.uiState.collect {} }
            advanceUntilIdle()

            val state = viewModel.uiState.value as ApiKeyUiState.Content
            assertEquals("", state.input)
            assertEquals(null, state.maskedKey)
            assertFalse(state.canSave)
            collect.cancel()
        }

    @Test
    fun typingANonBlankKey_enablesSave() =
        runTest(dispatcher) {
            val viewModel = viewModelWith(FakeApiKeyRepository())
            val collect = launch { viewModel.uiState.collect {} }

            viewModel.onInputChange("abc123")
            advanceUntilIdle()

            assertTrue((viewModel.uiState.value as ApiKeyUiState.Content).canSave)
            collect.cancel()
        }

    @Test
    fun typingOnlySpaces_keepsSaveDisabledAndStoresNothing() =
        runTest(dispatcher) {
            val repository = FakeApiKeyRepository()
            val viewModel = viewModelWith(repository)
            val collect = launch { viewModel.uiState.collect {} }

            viewModel.onInputChange("   ")
            viewModel.onSave()
            advanceUntilIdle()

            assertFalse((viewModel.uiState.value as ApiKeyUiState.Content).canSave)
            assertEquals(emptyList(), repository.savedKeys)
            collect.cancel()
        }

    @Test
    fun save_storesKeyClearsInputAndEmitsKeySaved() =
        runTest(dispatcher) {
            val repository = FakeApiKeyRepository()
            val viewModel = viewModelWith(repository)
            val collect = launch { viewModel.uiState.collect {} }
            viewModel.onInputChange("abc123-first-key-1111")

            viewModel.onSave()
            advanceUntilIdle()

            assertEquals(listOf("abc123-first-key-1111"), repository.savedKeys)
            val state = viewModel.uiState.value as ApiKeyUiState.Content
            assertEquals("", state.input)
            assertEquals("••••••••1111", state.maskedKey)
            assertEquals(ApiKeyUiEvent.KeySaved, viewModel.events.first())
            collect.cancel()
        }

    @Test
    fun reopen_showsTheStoredKeyMaskedNeverPlain() =
        runTest(dispatcher) {
            val viewModel = viewModelWith(FakeApiKeyRepository(storedKey = "abc123-first-key-1111"))
            val collect = launch { viewModel.uiState.collect {} }
            advanceUntilIdle()

            val state = viewModel.uiState.value as ApiKeyUiState.Content
            assertEquals("••••••••1111", state.maskedKey)
            assertFalse(state.toString().contains("abc123"))
            collect.cancel()
        }

    @Test
    fun saveSecondKey_replacesTheMaskedKey() =
        runTest(dispatcher) {
            val repository = FakeApiKeyRepository(storedKey = "abc123-first-key-1111")
            val viewModel = viewModelWith(repository)
            val collect = launch { viewModel.uiState.collect {} }
            viewModel.onInputChange("xyz789-second-key-2222")

            viewModel.onSave()
            advanceUntilIdle()

            val state = viewModel.uiState.value as ApiKeyUiState.Content
            assertEquals("••••••••2222", state.maskedKey)
            collect.cancel()
        }

    @Test
    fun saveFailure_showsErrorAndKeepsInput_thenClearsOnTyping() =
        runTest(dispatcher) {
            val viewModel = viewModelWith(FakeApiKeyRepository(failOnSave = true))
            val collect = launch { viewModel.uiState.collect {} }
            val events = mutableListOf<ApiKeyUiEvent>()
            val eventJob = launch { viewModel.events.collect { events += it } }
            viewModel.onInputChange("abc123-first-key-1111")

            viewModel.onSave()
            advanceUntilIdle()

            val failed = viewModel.uiState.value as ApiKeyUiState.Content
            assertTrue(failed.saveFailed)
            assertFalse(failed.isSaving)
            assertEquals("abc123-first-key-1111", failed.input)
            assertEquals(emptyList(), events)
            assertFalse(failed.toString().contains("abc123"))

            viewModel.onInputChange("abc123-first-key-11112")
            advanceUntilIdle()
            assertFalse((viewModel.uiState.value as ApiKeyUiState.Content).saveFailed)
            eventJob.cancel()
            collect.cancel()
        }

    @Test
    fun retryAfterSaveFailure_clearsErrorAndEmitsKeySaved() =
        runTest(dispatcher) {
            val repository = FakeApiKeyRepository(failOnSave = true)
            val viewModel = viewModelWith(repository)
            val collect = launch { viewModel.uiState.collect {} }
            viewModel.onInputChange("abc123-first-key-1111")

            viewModel.onSave()
            advanceUntilIdle()
            assertTrue((viewModel.uiState.value as ApiKeyUiState.Content).saveFailed)

            repository.failOnSave = false
            viewModel.onSave()
            advanceUntilIdle()

            val state = viewModel.uiState.value as ApiKeyUiState.Content
            assertFalse(state.saveFailed)
            assertEquals("", state.input)
            assertEquals(ApiKeyUiEvent.KeySaved, viewModel.events.first())
            collect.cancel()
        }

    @Test
    fun doubleTapSave_storesOnce() =
        runTest(dispatcher) {
            val repository = FakeApiKeyRepository()
            val viewModel = viewModelWith(repository)
            val collect = launch { viewModel.uiState.collect {} }
            viewModel.onInputChange("abc123-first-key-1111")

            viewModel.onSave()
            viewModel.onSave()
            advanceUntilIdle()

            assertEquals(1, repository.savedKeys.size)
            collect.cancel()
        }

    @Test
    fun typingWhileASaveIsInFlight_keepsTheNewTextAndDoesNotNavigateAway() =
        runTest(dispatcher) {
            val viewModel = viewModelWith(FakeApiKeyRepository())
            val collect = launch { viewModel.uiState.collect {} }
            val events = mutableListOf<ApiKeyUiEvent>()
            val eventJob = launch { viewModel.events.collect { events += it } }
            viewModel.onInputChange("abc123-first-key-1111")

            viewModel.onSave()
            viewModel.onInputChange("abc123-first-key-11112")
            advanceUntilIdle()

            val state = viewModel.uiState.value as ApiKeyUiState.Content
            assertEquals("abc123-first-key-11112", state.input)
            assertEquals(emptyList(), events)
            eventJob.cancel()
            collect.cancel()
        }

    private fun viewModelWith(repository: FakeApiKeyRepository) =
        ApiKeyViewModel(
            observeMaskedApiKey = ObserveMaskedApiKeyUseCase(repository),
            saveApiKey = SaveApiKeyUseCase(repository),
        )
}

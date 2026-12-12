package com.gokova.deutschquest.feature.template.presentation

import com.gokova.deutschquest.feature.template.domain.usecase.DecrementCounterUseCase
import com.gokova.deutschquest.feature.template.domain.usecase.GetCounterUseCase
import com.gokova.deutschquest.feature.template.domain.usecase.IncrementCounterUseCase
import com.gokova.deutschquest.feature.template.domain.usecase.ResetCounterUseCase
import com.gokova.deutschquest.feature.template.fake.FakeTemplateCounterRepository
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class TemplateCounterViewModelTest {
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeTemplateCounterRepository
    private lateinit var viewModel: TemplateCounterViewModel

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeTemplateCounterRepository(initialCount = 0)
        viewModel =
            TemplateCounterViewModel(
                getCounterUseCase = GetCounterUseCase(repository),
                incrementCounterUseCase = IncrementCounterUseCase(repository),
                decrementCounterUseCase = DecrementCounterUseCase(repository),
                resetCounterUseCase = ResetCounterUseCase(repository),
            )
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun uiState_initialState_emitsContentWithInitialCount() =
        runTest {
            val collectJob = launch(testDispatcher) { viewModel.uiState.collect {} }
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state is TemplateCounterUiState.Content)
            assertEquals(0, state.count)
            assertEquals(false, state.isResetEnabled)

            collectJob.cancel()
        }

    @Test
    fun onIncrement_incrementsCountInUiState() =
        runTest {
            val collectJob = launch(testDispatcher) { viewModel.uiState.collect {} }
            advanceUntilIdle()

            viewModel.onIncrement()
            advanceUntilIdle()

            val state = viewModel.uiState.value as TemplateCounterUiState.Content
            assertEquals(1, state.count)
            assertEquals(true, state.isResetEnabled)

            collectJob.cancel()
        }

    @Test
    fun onReset_resetsCountAndEmitsSnackbarEvent() =
        runTest {
            val collectJob = launch(testDispatcher) { viewModel.uiState.collect {} }
            advanceUntilIdle()

            viewModel.onIncrement()
            advanceUntilIdle()

            val events = mutableListOf<TemplateCounterUiEvent>()
            val eventJob = launch(testDispatcher) { viewModel.events.collect { events.add(it) } }

            viewModel.onReset()
            advanceUntilIdle()

            val state = viewModel.uiState.value as TemplateCounterUiState.Content
            assertEquals(0, state.count)
            assertEquals(1, events.size)
            assertTrue(events.first() is TemplateCounterUiEvent.ShowSnackbar)

            collectJob.cancel()
            eventJob.cancel()
        }
}

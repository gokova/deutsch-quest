package com.gokova.deutschquest.feature.onboarding.presentation

import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SetOnboardingDoneUseCase
import com.gokova.deutschquest.feature.onboarding.fake.FakeSettingsRepository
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
class OnboardingDoneViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun onDoneTapped_storesTheFlag_andEmitsOneEvent() =
        runTest(dispatcher) {
            val settings = FakeSettingsRepository(onboardingDone = false)
            val viewModel = OnboardingDoneViewModel(SetOnboardingDoneUseCase(settings))
            val events = mutableListOf<Unit>()
            val eventJob = launch { viewModel.events.collect { events += it } }

            viewModel.onDoneTapped()
            advanceUntilIdle()

            assertTrue(settings.observeOnboardingDone().first())
            assertEquals(1, events.size)
            eventJob.cancel()
        }

    @Test
    fun doubleTapDone_storesOnceAndEmitsOnce() =
        runTest(dispatcher) {
            val settings = FakeSettingsRepository(onboardingDone = false)
            val viewModel = OnboardingDoneViewModel(SetOnboardingDoneUseCase(settings))
            val events = mutableListOf<Unit>()
            val eventJob = launch { viewModel.events.collect { events += it } }

            viewModel.onDoneTapped()
            viewModel.onDoneTapped()
            advanceUntilIdle()

            assertEquals(1, events.size)
            eventJob.cancel()
        }

    @Test
    fun onDoneTapped_whenTheStoreFails_canBeRetried() =
        runTest(dispatcher) {
            var failing = true
            val flaky =
                object : SettingsRepository by FakeSettingsRepository() {
                    override suspend fun setOnboardingDone(done: Boolean) {
                        check(!failing) { "settings unavailable" }
                    }
                }
            val viewModel = OnboardingDoneViewModel(SetOnboardingDoneUseCase(flaky))
            val events = mutableListOf<Unit>()
            val eventJob = launch { viewModel.events.collect { events += it } }

            viewModel.onDoneTapped()
            advanceUntilIdle()
            assertEquals(0, events.size)
            assertFalse(viewModel.uiState.value.isSaving)
            assertTrue(viewModel.uiState.value.saveFailed)

            failing = false
            viewModel.onDoneTapped()
            advanceUntilIdle()

            assertEquals(1, events.size)
            assertFalse(viewModel.uiState.value.saveFailed)
            eventJob.cancel()
        }
}

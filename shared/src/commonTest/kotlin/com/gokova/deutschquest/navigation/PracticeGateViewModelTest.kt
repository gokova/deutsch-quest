package com.gokova.deutschquest.navigation

import com.gokova.deutschquest.feature.onboarding.data.repository.ApiKeyRepositoryImpl
import com.gokova.deutschquest.feature.onboarding.domain.model.MaskedApiKey
import com.gokova.deutschquest.feature.onboarding.domain.repository.ApiKeyRepository
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveMaskedApiKeyUseCase
import com.gokova.deutschquest.navigation.fake.FakeApiKeyStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class PracticeGateViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun startsInLoading_thenReflectsSaveAndRemoveEvenWithoutActiveUiCollector() =
        runTest(dispatcher) {
            val shared = MutableSharedFlow<MaskedApiKey?>()
            val fakeRepo =
                object : ApiKeyRepository {
                    override fun observeMasked() = shared

                    override suspend fun save(key: String) = Unit

                    override suspend fun remove() = Unit
                }
            val loadingVm = PracticeGateViewModel(ObserveMaskedApiKeyUseCase(fakeRepo))
            assertEquals(PracticeGateUiState.Loading, loadingVm.uiState.value)

            val repository = ApiKeyRepositoryImpl(FakeApiKeyStore(null))
            val viewModel = PracticeGateViewModel(ObserveMaskedApiKeyUseCase(repository))
            advanceUntilIdle()
            assertEquals(PracticeGateUiState.Ready(false), viewModel.uiState.value)

            repository.save("abc123-first-key-1111")
            advanceUntilIdle()
            assertEquals(PracticeGateUiState.Ready(true), viewModel.uiState.value)

            repository.remove()
            advanceUntilIdle()
            assertEquals(PracticeGateUiState.Ready(false), viewModel.uiState.value)
        }

    @Test
    fun upstreamError_fallsBackToReadyFalse() =
        runTest(dispatcher) {
            val failingRepository =
                object : ApiKeyRepository {
                    override fun observeMasked() =
                        flow<MaskedApiKey?> { throw IllegalStateException("keystore failed") }

                    override suspend fun save(key: String) = Unit

                    override suspend fun remove() = Unit
                }
            val viewModel = PracticeGateViewModel(ObserveMaskedApiKeyUseCase(failingRepository))

            advanceUntilIdle()

            assertEquals(PracticeGateUiState.Ready(false), viewModel.uiState.value)
        }
}

package com.gokova.deutschquest.feature.onboarding.presentation

import com.gokova.deutschquest.feature.onboarding.AppVersion
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.MaskedApiKey
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.feature.onboarding.domain.repository.ApiKeyRepository
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveMaskedApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveThemeUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveTutorLanguageUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.RemoveApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SetThemeUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SetTutorLanguageUseCase
import com.gokova.deutschquest.feature.onboarding.fake.FakeApiKeyRepository
import com.gokova.deutschquest.feature.onboarding.fake.FakeSettingsRepository
import com.gokova.deutschquest.feature.onboarding.opensAppLocaleSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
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

/** Covers E01-REQ-25 (Remove key, with confirm dialog): tapping Remove shows the confirm
 * state, Cancel leaves the stored key untouched, Confirm clears it. */
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun removeTapped_showsConfirmation_withoutTouchingTheStoredKey() =
        runTest(dispatcher) {
            val repository = FakeApiKeyRepository(storedKey = "abc123-first-key-1111")
            val viewModel = viewModelWith(repository)
            val collect = launch { viewModel.uiState.collect {} }
            advanceUntilIdle()

            viewModel.onRemoveTapped()
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.showingRemoveConfirm)
            assertEquals("••••••••1111", viewModel.uiState.value.maskedKey)
            collect.cancel()
        }

    @Test
    fun removeCancelled_hidesConfirmation_andKeepsTheStoredKey() =
        runTest(dispatcher) {
            val repository = FakeApiKeyRepository(storedKey = "abc123-first-key-1111")
            val viewModel = viewModelWith(repository)
            val collect = launch { viewModel.uiState.collect {} }
            viewModel.onRemoveTapped()
            advanceUntilIdle()

            viewModel.onRemoveCancelled()
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.showingRemoveConfirm)
            assertEquals("••••••••1111", viewModel.uiState.value.maskedKey)
            collect.cancel()
        }

    @Test
    fun removeConfirmed_clearsTheKey_andHidesConfirmation() =
        runTest(dispatcher) {
            val repository = FakeApiKeyRepository(storedKey = "abc123-first-key-1111")
            val viewModel = viewModelWith(repository)
            val collect = launch { viewModel.uiState.collect {} }
            viewModel.onRemoveTapped()
            advanceUntilIdle()

            viewModel.onRemoveConfirmed()
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.showingRemoveConfirm)
            assertEquals(null, viewModel.uiState.value.maskedKey)
            collect.cancel()
        }

    @Test
    fun selectingThemeAndTutorLanguage_updatesUiStateAndPersists() =
        runTest(dispatcher) {
            val settings = FakeSettingsRepository()
            val viewModel = viewModelWith(FakeApiKeyRepository(), settings)
            val collect = launch { viewModel.uiState.collect {} }
            advanceUntilIdle()

            viewModel.onThemeSelected(ThemePreference.DARK)
            viewModel.onTutorLanguageSelected(AppLanguage.TURKISH)
            advanceUntilIdle()

            assertEquals(ThemePreference.DARK, viewModel.uiState.value.theme)
            assertEquals(AppLanguage.TURKISH, viewModel.uiState.value.tutorLanguage)
            assertEquals(ThemePreference.DARK, settings.observeTheme().first())
            assertEquals(AppLanguage.TURKISH, settings.observeTutorLanguage().first())
            assertEquals(AppVersion.VERSION_NAME, viewModel.uiState.value.versionName)
            assertEquals(opensAppLocaleSettings(), viewModel.uiState.value.showsInterfaceLanguageRow)
            collect.cancel()
        }

    @Test
    fun removeConfirmed_whenStoreFails_emitsUpdateFailedEvent() =
        runTest(dispatcher) {
            val failingRepo =
                object : ApiKeyRepository {
                    override fun observeMasked() = flowOf(MaskedApiKey.of("abc123-first-key-1111"))

                    override suspend fun save(key: String) = Unit

                    override suspend fun remove() = error("keystore unavailable")
                }
            val viewModel = viewModelWith(failingRepo)
            val events = mutableListOf<SettingsUiEvent>()
            val collect = launch { viewModel.events.collect { events += it } }

            viewModel.onRemoveTapped()
            viewModel.onRemoveConfirmed()
            advanceUntilIdle()

            assertEquals(listOf<SettingsUiEvent>(SettingsUiEvent.UpdateFailed), events)
            collect.cancel()
        }

    @Test
    fun setTheme_whenStoreFails_emitsUpdateFailedEvent() =
        runTest(dispatcher) {
            val failingSettings =
                object : SettingsRepository by FakeSettingsRepository() {
                    override suspend fun setTheme(preference: ThemePreference) = error("disk full")
                }
            val viewModel = viewModelWith(FakeApiKeyRepository(), failingSettings)
            val events = mutableListOf<SettingsUiEvent>()
            val collect = launch { viewModel.events.collect { events += it } }

            viewModel.onThemeSelected(ThemePreference.DARK)
            advanceUntilIdle()

            assertEquals(listOf<SettingsUiEvent>(SettingsUiEvent.UpdateFailed), events)
            collect.cancel()
        }

    private fun viewModelWith(
        repository: ApiKeyRepository,
        settings: SettingsRepository = FakeSettingsRepository(),
    ): SettingsViewModel =
        SettingsViewModel(
            observeMaskedApiKey = ObserveMaskedApiKeyUseCase(repository),
            removeApiKey = RemoveApiKeyUseCase(repository),
            observeTheme = ObserveThemeUseCase(settings),
            setTheme = SetThemeUseCase(settings),
            observeTutorLanguage = ObserveTutorLanguageUseCase(settings),
            setTutorLanguage = SetTutorLanguageUseCase(settings),
        )
}

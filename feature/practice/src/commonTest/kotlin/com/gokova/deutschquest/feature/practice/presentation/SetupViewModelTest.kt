package com.gokova.deutschquest.feature.practice.presentation

import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.Suggestions
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.feature.practice.domain.model.DEFAULT_SESSION_OPTIONS
import com.gokova.deutschquest.feature.practice.domain.usecase.LoadSetupUseCase
import com.gokova.deutschquest.feature.practice.fake.FakeSessionRepository
import com.gokova.deutschquest.feature.practice.fake.FakeSuggestionRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SetupViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val sessions = FakeSessionRepository(DEFAULT_SESSION_OPTIONS)
    private val suggestions = FakeSuggestionRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.opened(): Pair<SetupViewModel, () -> SetupUiState.Content> {
        val viewModel = SetupViewModel(LoadSetupUseCase(sessions, suggestions))
        viewModel.load()
        advanceUntilIdle()
        return viewModel to { assertIs<SetupUiState.Content>(viewModel.uiState.value) }
    }

    @Test
    fun theFirstOpening_hasTheDefaultsAndPresetFocuses() =
        runTest(dispatcher) {
            val (_, state) = opened()

            assertEquals(DEFAULT_SESSION_OPTIONS, state().options)
            assertEquals(
                listOf(
                    "CASE_ENDINGS",
                    "ADJECTIVE_ENDINGS",
                    "PREPOSITIONS_AND_CASE",
                    "VERB_CONJUGATION",
                    "GENDER_AND_ARTICLES",
                ),
                state().focusChips,
            )
            assertEquals(emptyList(), state().topicChips)
        }

    @Test
    fun aLaterOpening_hasTheLastChoices_withoutHarder_andTheCachedChips() =
        runTest(dispatcher) {
            val last =
                SessionOptions(
                    levels = listOf(Level.A2, Level.B1),
                    itemCount = 10,
                    mode = PracticeMode.HARD,
                    topic = "Sport",
                    harder = true,
                )
            sessions.latest = last
            suggestions.stored = Suggestions(listOf("Reisen"), listOf("Passiv"))

            val (_, state) = opened()

            assertEquals(last.copy(harder = false), state().options)
            assertEquals(listOf("Passiv"), state().focusChips)
            assertEquals(listOf("Reisen", "Sport"), state().topicChips)
        }

    @Test
    fun theRows_changeTheChosenOptions_andAnEmptyCustomMeansTutorPicks() =
        runTest(dispatcher) {
            val (viewModel, state) = opened()

            viewModel.onEdit { withLevel(Level.A2) }
            viewModel.onEdit { withCount(6) }
            viewModel.onEdit { withMode(PracticeMode.MIXED) }
            viewModel.onEdit { withFocus("CASE_ENDINGS") }
            viewModel.onEdit { withTopic("Reisen") }

            assertEquals(
                SessionOptions(
                    listOf(Level.A1, Level.A2),
                    6,
                    PracticeMode.MIXED,
                    focus = "CASE_ENDINGS",
                    topic = "Reisen",
                ),
                state().chosenOptions(),
            )

            viewModel.onEdit { withCustomFocus("   ") }
            viewModel.onEdit { withCustomTopic("   ") }
            assertNull(state().chosenOptions().focus)
            assertNull(state().chosenOptions().topic)

            viewModel.onEdit { withCustomFocus("Passiv") }
            viewModel.onEdit { withCustomTopic("  Berge ") }
            assertEquals("Passiv", state().chosenOptions().focus)
            assertEquals("Berge", state().chosenOptions().topic)

            viewModel.onEdit { withFocus(null) }
            viewModel.onEdit { withTopic(null) }
            assertNull(state().customFocus)
            assertNull(state().customTopic)
            assertNull(state().chosenOptions().focus)
            assertNull(state().chosenOptions().topic)
        }

    @Test
    fun aFailedRead_stillOpensWithTheDefaults() =
        runTest(dispatcher) {
            sessions.failLatestOptions = true

            val (_, state) = opened()

            assertEquals(DEFAULT_SESSION_OPTIONS, state().options)
        }

    @Test
    fun customText_isOneLineOfAtMostEightyCharacters() =
        runTest(dispatcher) {
            val (viewModel, state) = opened()

            viewModel.onEdit { withCustomFocus("a\r\nb\u2028" + "c".repeat(100)) }

            assertEquals("a b " + "c".repeat(76), state().customFocus)
        }

    @Test
    fun including_doesNotDuplicateRememberedPresetOrCachedChips() =
        runTest(dispatcher) {
            sessions.latest =
                DEFAULT_SESSION_OPTIONS.copy(focus = "CASE_ENDINGS", topic = "Reisen")
            suggestions.stored = Suggestions(listOf("Reisen", "Sport"), emptyList())

            val (_, state) = opened()

            assertEquals(1, state().focusChips.count { it == "CASE_ENDINGS" })
            assertEquals(listOf("Reisen", "Sport"), state().topicChips)
        }

    @Test
    fun reset_loadsAgainOnTheNextOpening() =
        runTest(dispatcher) {
            val (viewModel, state) = opened()
            viewModel.onEdit { withCount(10) }
            viewModel.load()
            assertEquals(10, state().options.itemCount)

            viewModel.reset()
            viewModel.load()
            advanceUntilIdle()

            assertEquals(8, state().options.itemCount)
        }
}

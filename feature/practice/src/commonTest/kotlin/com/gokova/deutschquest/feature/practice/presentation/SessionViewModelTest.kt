package com.gokova.deutschquest.feature.practice.presentation

import com.gokova.deutschquest.core.ai.domain.PracticeData
import com.gokova.deutschquest.core.ai.domain.Suggestions
import com.gokova.deutschquest.feature.practice.domain.usecase.LeaveSessionUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.RefreshSuggestionsUseCase
import com.gokova.deutschquest.feature.practice.fake.FakeSuggestionRepository
import kotlinx.coroutines.CoroutineScope
import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.ReplyGrade
import com.gokova.deutschquest.core.ai.domain.ReplyItem
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TokenUsage
import com.gokova.deutschquest.core.ai.domain.TutorError
import com.gokova.deutschquest.core.ai.domain.TutorException
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.feature.practice.domain.TurnPolicy
import com.gokova.deutschquest.feature.practice.domain.usecase.GetSessionSnapshotUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.PlayTurnUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.StartSessionUseCase
import com.gokova.deutschquest.feature.practice.fake.FakePracticeClock
import com.gokova.deutschquest.feature.practice.fake.FakeSessionRepository
import com.gokova.deutschquest.feature.practice.fake.FakeTutorProvider
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val options =
        SessionOptions(listOf(Level.A2, Level.B1), itemCount = 4, mode = PracticeMode.STANDARD)
    private val repository = FakeSessionRepository(options)
    private val suggestionRepository = FakeSuggestionRepository()
    private var language = TutorLanguage.ENGLISH
    private val failure = Result.failure<TutorReply>(TutorException(TutorError.Network))

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(provider: FakeTutorProvider): SessionViewModel {
        return viewModel(repository, provider)
    }

    private fun viewModel(
        repository: FakeSessionRepository,
        provider: FakeTutorProvider,
    ): SessionViewModel {
        val clock = FakePracticeClock()
        val scope = CoroutineScope(dispatcher)
        return SessionViewModel(
            StartSessionUseCase(repository, { language }, clock),
            PlayTurnUseCase(repository, provider, TurnPolicy(), clock),
            GetSessionSnapshotUseCase(repository),
            LeaveSessionUseCase(repository, clock, scope),
            RefreshSuggestionsUseCase(repository, suggestionRepository, provider, scope),
        )
    }

    private fun reply(
        items: List<ReplyItem> = emptyList(),
        grades: List<ReplyGrade> = emptyList(),
    ) = Result.success(
        TutorReply(
            "text",
            "pinned",
            "topic",
            emptyList(),
            items,
            grades,
            emptyList(),
            TokenUsage(1, 1),
        ),
    )

    private val opening =
        reply(
            items =
                listOf("1" to Level.A2, "2" to Level.A2, "3" to Level.B1, "4" to Level.B1)
                    .map { ReplyItem(it.first, it.second) },
        )

    private fun grade(
        id: String,
        correct: Boolean,
    ) = ReplyGrade(
        id,
        correct,
        null,
        "a",
        "b",
        "why",
        MistakeCategory.CASE_ENDINGS.takeIf { !correct },
    )

    private fun TestScope.opened(viewModel: SessionViewModel): SessionUiState.Content {
        viewModel.start(options)
        advanceUntilIdle()
        return assertIs(viewModel.uiState.value)
    }

    @Test
    fun aPendingSend_showsTheAnswer_andIgnoresASecondSend() =
        runTest(dispatcher) {
            val provider = FakeTutorProvider(mutableListOf(opening, failure))
            val viewModel = viewModel(provider)
            opened(viewModel)
            provider.gate = CompletableDeferred()

            viewModel.onSend("my answer")
            viewModel.onSend("another")
            advanceUntilIdle()

            val pending = assertIs<SessionUiState.Content>(viewModel.uiState.value)
            assertEquals(true, pending.isSending)
            assertEquals("my answer", pending.messages.last().text)
            assertEquals(2, provider.requests.size)
        }

    @Test
    fun aFailedSend_keepsTheStoredAnswer_enablesSend_andEmitsOneEvent() =
        runTest(dispatcher) {
            val viewModel = viewModel(FakeTutorProvider(mutableListOf(opening, failure)))
            val events = mutableListOf<SessionUiEvent>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.events.toList(events)
            }
            opened(viewModel)

            viewModel.onSend("my answer")
            advanceUntilIdle()

            val content = assertIs<SessionUiState.Content>(viewModel.uiState.value)
            assertEquals(false, content.isSending)
            assertEquals("my answer", content.messages.last().text)
            assertEquals(listOf<SessionUiEvent>(SessionUiEvent.ShowGenericFailure), events)
        }

    @Test
    fun aFailedOpening_canBeRetried() =
        runTest(dispatcher) {
            val viewModel = viewModel(FakeTutorProvider(mutableListOf(failure, opening)))
            viewModel.start(options)
            advanceUntilIdle()
            assertEquals(SessionUiState.OpenFailed, viewModel.uiState.value)

            viewModel.onRetryOpen()
            advanceUntilIdle()

            assertIs<SessionUiState.Content>(viewModel.uiState.value)
        }

    @Test
    fun startingAgain_doesNotCallTheTutorAgain() =
        runTest(dispatcher) {
            val provider = FakeTutorProvider(mutableListOf(opening))
            val viewModel = viewModel(provider)
            opened(viewModel)

            opened(viewModel)

            assertEquals(1, provider.requests.size)
        }

    @Test
    fun theSummary_appearsOnlyWhenFinished_withScoreLevelsAndMistakes() =
        runTest(dispatcher) {
            val grades =
                reply(
                    grades =
                        listOf(
                            grade("1", true),
                            grade("2", true),
                            grade("3", false),
                            grade("4", false),
                        ),
                )
            val viewModel = viewModel(FakeTutorProvider(mutableListOf(opening, grades)))
            assertNull(opened(viewModel).summary)

            viewModel.onSend("answers")
            advanceUntilIdle()

            val content = assertIs<SessionUiState.Content>(viewModel.uiState.value)
            assertEquals(
                4,
                content.messages
                    .last()
                    .grades.size,
            )
            assertEquals(
                SessionSummaryUi(
                    correctCount = 2,
                    totalCount = 4,
                    perLevel = listOf(LevelScoreUi(Level.B1, 0, 2), LevelScoreUi(Level.A2, 2, 2)),
                    mistakeCounts = listOf(MistakeCountUi(MistakeCategory.CASE_ENDINGS, 2)),
                ),
                content.summary,
            )
        }

    @Test
    fun open_usesTheGivenOptionsAndTheStoredTutorLanguage() =
        runTest(dispatcher) {
            language = TutorLanguage.TURKISH
            val provider = FakeTutorProvider(mutableListOf(opening))
            opened(viewModel(provider))

            assertEquals(
                FakeSessionRepository.CreatedSessionArgs(
                    ExerciseType.LUECKENTEXT,
                    options,
                    TutorLanguage.TURKISH,
                    "COLD",
                ),
                repository.lastCreatedArgs,
            )
            assertEquals(TutorLanguage.TURKISH, provider.requests.single().tutorLanguage)
        }

    @Test
    fun replacingAnActiveSession_emitsSavedToRecent() =
        runTest(dispatcher) {
            repository.leftAnother = true
            val viewModel = viewModel(FakeTutorProvider(mutableListOf(opening)))
            val events = mutableListOf<SessionUiEvent>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.events.toList(events)
            }

            opened(viewModel)

            assertEquals(listOf<SessionUiEvent>(SessionUiEvent.ShowSavedToRecent), events)
        }

    @Test
    fun leavingTheScreen_marksTheSessionLeft() =
        runTest(dispatcher) {
            val viewModel = viewModel(FakeTutorProvider(mutableListOf(opening)))
            opened(viewModel)

            viewModel.onCleared()
            advanceUntilIdle()

            assertEquals(listOf(1L), repository.leftSessionIds)
        }

    @Test
    fun aFinishedSession_cachesSuggestions_andAFailureKeepsTheOldOnes() =
        runTest(dispatcher) {
            val all = listOf("1", "2", "3", "4").map { grade(it, it != "4") }
            val provider =
                FakeTutorProvider(
                    mutableListOf(opening, reply(grades = all), opening, reply(grades = all)),
                )
            provider.suggestions =
                Result.success(Suggestions(listOf("Reisen"), listOf("Passiv"), TokenUsage(3, 4)))
            val first = viewModel(provider)
            opened(first)
            first.onSend("answers")
            advanceUntilIdle()

            assertEquals(listOf("Reisen"), suggestionRepository.stored?.topics)
            assertEquals(listOf("Passiv"), suggestionRepository.stored?.focuses)
            assertEquals(listOf(TokenUsage(3, 4)), repository.addedTokens)
            val req = provider.suggestionRequests.single()
            assertEquals(listOf(Level.A2, Level.B1), req.levels)
            assertEquals(TutorLanguage.ENGLISH, req.tutorLanguage)
            assertEquals(listOf(MistakeCategory.CASE_ENDINGS), req.mistakeCategories)
            assertEquals(0L, repository.recentPracticeSessionIds.last())

            provider.suggestions = Result.failure(TutorException(TutorError.Network))
            val second = viewModel(FakeSessionRepository(options), provider)
            opened(second)
            second.onSend("answers")
            advanceUntilIdle()

            assertEquals(2, provider.suggestionRequests.size)
            assertEquals(listOf("Reisen"), suggestionRepository.stored?.topics)
        }

    @Test
    fun onRetryOpen_setsOpeningWhilePending_andIgnoresWhenNotOpenFailed() =
        runTest(dispatcher) {
            val provider = FakeTutorProvider(mutableListOf(failure, opening))
            val viewModel = viewModel(provider)
            viewModel.start(options)
            advanceUntilIdle()
            assertEquals(SessionUiState.OpenFailed, viewModel.uiState.value)

            provider.gate = CompletableDeferred()
            viewModel.onRetryOpen()
            assertEquals(SessionUiState.Opening, viewModel.uiState.value)
            viewModel.onRetryOpen()
            advanceUntilIdle()
            assertEquals(2, provider.requests.size)
            provider.gate?.complete(Unit)
            advanceUntilIdle()
            assertIs<SessionUiState.Content>(viewModel.uiState.value)

            viewModel.onRetryOpen()
            advanceUntilIdle()
            assertEquals(2, provider.requests.size)
        }

    @Test
    fun onSend_ignoresBlankAndFinished_andHandlesStoreOrSaveFailures() =
        runTest(dispatcher) {
            val singleOptions =
                SessionOptions(listOf(Level.A1), itemCount = 2, mode = PracticeMode.STANDARD)
            val singleRepo = FakeSessionRepository(singleOptions)
            val open2 = reply(items = listOf(ReplyItem("1", Level.A1), ReplyItem("2", Level.A1)))
            val partial = reply(grades = listOf(grade("1", true)))
            val finish = reply(grades = listOf(grade("2", false)))
            val provider = FakeTutorProvider(mutableListOf(open2, partial, partial, finish))
            val vm = viewModel(singleRepo, provider)
            val events = mutableListOf<SessionUiEvent>()
            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) { vm.events.toList(events) }
            vm.start(singleOptions)
            advanceUntilIdle()

            val beforeBlank = vm.uiState.value
            vm.onSend("   ")
            assertEquals(beforeBlank, vm.uiState.value)

            singleRepo.failStoreUserMessage = true
            vm.onSend("lost")
            advanceUntilIdle()
            val afterStoreFail = assertIs<SessionUiState.Content>(vm.uiState.value)
            assertEquals(1, afterStoreFail.messages.size)

            singleRepo.failStoreUserMessage = false
            singleRepo.failApplyTutorTurn = true
            vm.onSend("1: a")
            advanceUntilIdle()
            assertEquals(2, events.size)

            singleRepo.failApplyTutorTurn = false
            vm.onSend("1: a")
            advanceUntilIdle()
            vm.onSend("2: b")
            advanceUntilIdle()
            val done = assertIs<SessionUiState.Content>(vm.uiState.value)
            assertEquals(true, done.isFinished)
            assertEquals(emptyList(), done.summary?.perLevel)

            vm.onSend("after finish")
            advanceUntilIdle()
            assertEquals(done, vm.uiState.value)
            assertEquals(2, events.size)
            assertEquals(4, provider.requests.size)
        }

    @Test
    fun aGradedTurn_mapsEveryFieldOfARowAndTheExercise() =
        runTest(dispatcher) {
            val wrong =
                ReplyGrade("1", false, null, "right", "typed", "why", MistakeCategory.WORD_ORDER)
            val provider =
                FakeTutorProvider(mutableListOf(opening, reply(grades = listOf(wrong))))
            val viewModel = viewModel(provider)
            opened(viewModel)

            viewModel.onSend("typed")
            advanceUntilIdle()

            val content = assertIs<SessionUiState.Content>(viewModel.uiState.value)
            assertEquals("pinned", content.pinnedText)
            assertEquals(listOf(false, true, false), content.messages.map { it.fromUser })
            assertEquals(
                listOf(
                    GradeRowUi("1", false, "right", "typed", "why", MistakeCategory.WORD_ORDER),
                ),
                content.messages.last().grades,
            )
        }

    @Test
    fun theSummary_listsTheMostFrequentMistakeFirst() =
        runTest(dispatcher) {
            val grades =
                listOf(
                    MistakeCategory.GENDER_AND_ARTICLES,
                    MistakeCategory.WORD_ORDER,
                    MistakeCategory.WORD_ORDER,
                    MistakeCategory.CASE_ENDINGS,
                ).mapIndexed { index, category ->
                    ReplyGrade("${index + 1}", false, null, "a", "b", "why", category)
                }
            val viewModel =
                viewModel(FakeTutorProvider(mutableListOf(opening, reply(grades = grades))))
            opened(viewModel)

            viewModel.onSend("answers")
            advanceUntilIdle()

            val content = assertIs<SessionUiState.Content>(viewModel.uiState.value)
            assertEquals(
                listOf(
                    MistakeCategory.WORD_ORDER,
                    MistakeCategory.GENDER_AND_ARTICLES,
                    MistakeCategory.CASE_ENDINGS,
                ),
                content.summary?.mistakeCounts?.map { it.category },
            )
        }

    @Test
    fun aThrowingStore_endsAsOpenFailed_andRetryRecovers() =
        runTest(dispatcher) {
            repository.failCreateSession = true
            val viewModel = viewModel(FakeTutorProvider(mutableListOf(opening)))
            viewModel.start(options)
            advanceUntilIdle()
            assertEquals(SessionUiState.OpenFailed, viewModel.uiState.value)

            repository.failCreateSession = false
            viewModel.onRetryOpen()
            advanceUntilIdle()

            assertIs<SessionUiState.Content>(viewModel.uiState.value)
        }

    @Test
    fun retry_afterASavedOpeningThatCouldNotBeRead_showsItWithoutANewCall() =
        runTest(dispatcher) {
            repository.loseReadAfterApply = true
            val provider = FakeTutorProvider(mutableListOf(opening))
            val viewModel = viewModel(provider)
            viewModel.start(options)
            advanceUntilIdle()
            assertEquals(SessionUiState.OpenFailed, viewModel.uiState.value)

            viewModel.onRetryOpen()
            advanceUntilIdle()

            assertIs<SessionUiState.Content>(viewModel.uiState.value)
            assertEquals(1, provider.requests.size)
        }

    @Test
    fun aFailedSend_withAnUnreadableSession_goesBackToTheEarlierContent() =
        runTest(dispatcher) {
            val viewModel = viewModel(FakeTutorProvider(mutableListOf(opening)))
            val events = mutableListOf<SessionUiEvent>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.events.toList(events)
            }
            val before = opened(viewModel)
            repository.missingSession = true

            viewModel.onSend("never stored")
            advanceUntilIdle()

            assertEquals(before, viewModel.uiState.value)
            assertEquals(listOf<SessionUiEvent>(SessionUiEvent.ShowGenericFailure), events)
        }

    @Test
    fun resendingAnUnansweredAnswer_showsItOnce() =
        runTest(dispatcher) {
            val provider = FakeTutorProvider(mutableListOf(opening, failure, failure))
            val viewModel = viewModel(provider)
            opened(viewModel)
            viewModel.onSend("my answer")
            advanceUntilIdle()
            provider.gate = CompletableDeferred()

            viewModel.onSend("my answer")

            val pending = assertIs<SessionUiState.Content>(viewModel.uiState.value)
            assertEquals(1, pending.messages.count { it.text == "my answer" })
        }

    @Test
    fun leavingWhileCreateSessionIsInFlight_marksTheCreatedRowLeft() =
        runTest(dispatcher) {
            val gate = CompletableDeferred<Unit>()
            repository.createGate = gate
            val provider = FakeTutorProvider(mutableListOf(opening))
            val viewModel = viewModel(provider)

            viewModel.start(options)
            advanceUntilIdle()
            viewModel.onCleared()
            gate.complete(Unit)
            advanceUntilIdle()

            assertEquals(listOf(1L), repository.leftSessionIds)
            assertEquals(0, provider.requests.size)
        }

    @Test
    fun refreshSuggestions_forwardsLanguageAndRecentTopics_andDropsStaleResponses() =
        runTest(dispatcher) {
            language = TutorLanguage.TURKISH
            val repo1 =
                FakeSessionRepository(
                    options,
                    practiceData = PracticeData(recentTopics = listOf("Wetter")),
                )
            val repo2 =
                FakeSessionRepository(
                    options,
                    practiceData = PracticeData(recentTopics = listOf("Wetter")),
                )
            val all = listOf("1", "2", "3", "4").map { grade(it, it != "4") }
            val slowGate = CompletableDeferred<Unit>()
            val provider =
                FakeTutorProvider(
                    mutableListOf(opening, reply(grades = all), opening, reply(grades = all)),
                )
            provider.queuedSuggestions.add(
                slowGate to
                    Result.success(
                        Suggestions(listOf("Old"), listOf("OldFocus"), TokenUsage(1, 1)),
                    ),
            )
            provider.queuedSuggestions.add(
                null to
                    Result.success(
                        Suggestions(listOf("Fresh"), listOf("FreshFocus"), TokenUsage(2, 2)),
                    ),
            )
            val scope = CoroutineScope(dispatcher)
            val refresher =
                RefreshSuggestionsUseCase(repo2, suggestionRepository, provider, scope)
            val clock = FakePracticeClock()
            val first =
                SessionViewModel(
                    StartSessionUseCase(repo1, { language }, clock),
                    PlayTurnUseCase(repo1, provider, TurnPolicy(), clock),
                    GetSessionSnapshotUseCase(repo1),
                    LeaveSessionUseCase(repo1, clock, scope),
                    refresher,
                )
            val second =
                SessionViewModel(
                    StartSessionUseCase(repo2, { language }, clock),
                    PlayTurnUseCase(repo2, provider, TurnPolicy(), clock),
                    GetSessionSnapshotUseCase(repo2),
                    LeaveSessionUseCase(repo2, clock, scope),
                    refresher,
                )

            opened(first)
            first.onSend("answers")
            advanceUntilIdle()
            opened(second)
            second.onSend("answers")
            advanceUntilIdle()
            slowGate.complete(Unit)
            advanceUntilIdle()

            assertEquals(listOf("Fresh"), suggestionRepository.stored?.topics)
            assertEquals(listOf("FreshFocus"), suggestionRepository.stored?.focuses)
            assertEquals(TutorLanguage.TURKISH, provider.suggestionRequests.last().tutorLanguage)
            assertEquals(listOf("Wetter"), provider.suggestionRequests.last().recentTopics)
        }
}

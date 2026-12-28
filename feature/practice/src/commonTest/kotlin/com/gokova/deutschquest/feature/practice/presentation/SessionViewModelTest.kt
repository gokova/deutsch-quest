package com.gokova.deutschquest.feature.practice.presentation

import androidx.lifecycle.SavedStateHandle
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
import com.gokova.deutschquest.feature.practice.domain.AppOpenTracker
import com.gokova.deutschquest.feature.practice.domain.TurnPolicy
import com.gokova.deutschquest.feature.practice.domain.model.AppOpen
import com.gokova.deutschquest.feature.practice.domain.model.OpenKind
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
        savedState: SavedStateHandle = SavedStateHandle(),
        tracker: AppOpenTracker? = null,
        leave: LeaveSessionUseCase? = null,
    ): SessionViewModel {
        val clock = FakePracticeClock()
        val scope = CoroutineScope(dispatcher)
        val opens = tracker ?: AppOpenTracker(clock)
        val leaveUseCase = leave ?: LeaveSessionUseCase(repository, clock, scope, opens)
        return SessionViewModel(
            StartSessionUseCase(
                repository,
                { language },
                clock,
                opens,
                leaveUseCase,
            ),
            PlayTurnUseCase(repository, provider, TurnPolicy(), clock),
            GetSessionSnapshotUseCase(repository),
            leaveUseCase,
            RefreshSuggestionsUseCase(repository, suggestionRepository, provider, scope),
            savedState,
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
    fun aFailedSend_keepsTheStoredAnswer_andShowsTheNotice() =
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
            assertEquals(SessionFailure.UNREACHABLE, content.failure)
            assertEquals(emptyList(), events)
        }

    @Test
    fun eachTutorFailure_showsItsOwnNotice_andBlocksSend() =
        runTest(dispatcher) {
            val expected =
                mapOf(
                    TutorError.Unavailable to SessionFailure.BUSY,
                    TutorError.RateLimited to SessionFailure.RATE_LIMITED,
                    TutorError.InvalidKey to SessionFailure.KEY_REJECTED,
                    TutorError.ModelRetired to SessionFailure.MODEL_RETIRED,
                )
            expected.forEach { (error, failure) ->
                val failed = Result.failure<TutorReply>(TutorException(error))
                val provider = FakeTutorProvider(mutableListOf(opening, failed))
                val viewModel = viewModel(FakeSessionRepository(options), provider)
                opened(viewModel)

                viewModel.onSend("my answer")
                advanceUntilIdle()
                viewModel.onSend("another")
                advanceUntilIdle()

                val content = assertIs<SessionUiState.Content>(viewModel.uiState.value)
                assertEquals(failure, content.failure)
                assertEquals(2, provider.requests.size)
            }
        }

    @Test
    fun retry_resendsTheStoredAnswerOnce() =
        runTest(dispatcher) {
            val graded = reply(grades = listOf(grade("1", true)))
            val provider = FakeTutorProvider(mutableListOf(opening, failure, graded))
            val viewModel = viewModel(provider)
            opened(viewModel)
            viewModel.onSend("my answer")
            advanceUntilIdle()

            viewModel.onRetry()
            viewModel.onRetry()
            advanceUntilIdle()

            val content = assertIs<SessionUiState.Content>(viewModel.uiState.value)
            assertNull(content.failure)
            assertEquals(listOf("my answer"), repository.storedUserMessages)
            assertEquals(3, provider.requests.size)
        }

    @Test
    fun aRestoredSession_showsTheUnansweredAnswer_andCallsNobodyUntilRetry() =
        runTest(dispatcher) {
            val savedState = SavedStateHandle()
            val first = FakeTutorProvider(mutableListOf(opening, failure))
            val before = viewModel(repository, first, savedState)
            opened(before)
            before.onSend("my answer")
            advanceUntilIdle()
            val tracker = AppOpenTracker(FakePracticeClock())
            val provider = FakeTutorProvider(mutableListOf(reply()))

            val restored = viewModel(repository, provider, savedState, tracker)
            val content = opened(restored)

            assertEquals(SessionFailure.NO_REPLY, content.failure)
            assertEquals("my answer", content.messages.last().text)
            assertEquals(0, provider.requests.size)
            assertNull(tracker.pending)
            tracker.onBackground()
            tracker.onForeground()
            assertNull(tracker.pending)
            restored.onRetry()
            advanceUntilIdle()
            assertEquals(1, provider.requests.size)
        }

    @Test
    fun aRestoredSession_withoutMessages_waitsForRetry() =
        runTest(dispatcher) {
            val savedState = SavedStateHandle()
            val before =
                viewModel(repository, FakeTutorProvider(mutableListOf(failure)), savedState)
            before.start(options)
            advanceUntilIdle()
            val tracker = AppOpenTracker(FakePracticeClock())
            val provider = FakeTutorProvider(mutableListOf(opening))

            val restored = viewModel(repository, provider, savedState, tracker)
            restored.start(options)
            advanceUntilIdle()

            assertEquals(
                SessionUiState.OpenFailed(SessionFailure.NO_REPLY),
                restored.uiState.value,
            )
            assertEquals(0, provider.requests.size)
            assertNull(tracker.pending)
            restored.onRetry()
            advanceUntilIdle()
            assertIs<SessionUiState.Content>(restored.uiState.value)
        }

    @Test
    fun aFailedOpening_canBeRetried() =
        runTest(dispatcher) {
            val viewModel = viewModel(FakeTutorProvider(mutableListOf(failure, opening)))
            viewModel.start(options)
            advanceUntilIdle()
            assertEquals(SessionUiState.OpenFailed(SessionFailure.UNREACHABLE), viewModel.uiState.value)

            viewModel.onRetry()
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
                    AppOpen(OpenKind.COLD, 0),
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
    fun leavingTheScreen_marksTheSessionLeft_andAllowsAWarmOpen() =
        runTest(dispatcher) {
            val tracker = AppOpenTracker(FakePracticeClock())
            val viewModel = viewModel(repository, FakeTutorProvider(mutableListOf(opening)), tracker = tracker)
            opened(viewModel)

            viewModel.onCleared()
            advanceUntilIdle()
            tracker.onBackground()
            tracker.onForeground()

            assertEquals(listOf(1L), repository.leftSessionIds)
            assertEquals(AppOpen(OpenKind.WARM, 0), tracker.pending)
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
    fun onRetry_setsOpeningWhilePending_andIgnoresWhenNotOpenFailed() =
        runTest(dispatcher) {
            val provider = FakeTutorProvider(mutableListOf(failure, opening))
            val viewModel = viewModel(provider)
            viewModel.start(options)
            advanceUntilIdle()
            assertEquals(SessionUiState.OpenFailed(SessionFailure.UNREACHABLE), viewModel.uiState.value)

            provider.gate = CompletableDeferred()
            viewModel.onRetry()
            assertEquals(SessionUiState.Opening, viewModel.uiState.value)
            viewModel.onRetry()
            advanceUntilIdle()
            assertEquals(2, provider.requests.size)
            provider.gate?.complete(Unit)
            advanceUntilIdle()
            assertIs<SessionUiState.Content>(viewModel.uiState.value)

            viewModel.onRetry()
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
            assertEquals("lost", afterStoreFail.unsentAnswer)

            singleRepo.failStoreUserMessage = false
            singleRepo.failApplyTutorTurn = true
            vm.onSend("1: a")
            advanceUntilIdle()
            assertEquals(2, events.size)

            singleRepo.failApplyTutorTurn = false
            vm.onRetry()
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
            assertEquals(SessionUiState.OpenFailed(), viewModel.uiState.value)

            repository.failCreateSession = false
            viewModel.onRetry()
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
            assertEquals(SessionUiState.OpenFailed(), viewModel.uiState.value)

            viewModel.onRetry()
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

            assertEquals(before.copy(unsentAnswer = "never stored"), viewModel.uiState.value)
            assertEquals(listOf<SessionUiEvent>(SessionUiEvent.ShowSaveFailed), events)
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

            viewModel.onRetry()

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
            val leave1 = LeaveSessionUseCase(repo1, clock, scope, AppOpenTracker(clock))
            val leave2 = LeaveSessionUseCase(repo2, clock, scope, AppOpenTracker(clock))
            val first =
                SessionViewModel(
                    StartSessionUseCase(repo1, { language }, clock, AppOpenTracker(clock), leave1),
                    PlayTurnUseCase(repo1, provider, TurnPolicy(), clock),
                    GetSessionSnapshotUseCase(repo1),
                    leave1,
                    refresher,
                    SavedStateHandle(),
                )
            val second =
                SessionViewModel(
                    StartSessionUseCase(repo2, { language }, clock, AppOpenTracker(clock), leave2),
                    PlayTurnUseCase(repo2, provider, TurnPolicy(), clock),
                    GetSessionSnapshotUseCase(repo2),
                    leave2,
                    refresher,
                    SavedStateHandle(),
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

    @Test
    fun anOpenDuringAnExercise_isNotCreditedToTheNextSession() =
        runTest(dispatcher) {
            val tracker = AppOpenTracker(FakePracticeClock())
            val provider = FakeTutorProvider(mutableListOf(opening, failure))
            val viewModel = viewModel(repository, provider, SavedStateHandle(), tracker)
            opened(viewModel)
            tracker.onBackground()
            tracker.onForeground()

            viewModel.onSend("my answer")
            advanceUntilIdle()

            assertNull(tracker.pending)
        }

    @Test
    fun aSavedReplyThatCouldNotBeReadBack_isNotReportedAsMissing() =
        runTest(dispatcher) {
            val provider = FakeTutorProvider(mutableListOf(opening, reply()))
            val viewModel = viewModel(provider)
            val events = mutableListOf<SessionUiEvent>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.events.toList(events)
            }
            opened(viewModel)
            repository.loseReadAfterApply = true

            viewModel.onSend("my answer")
            advanceUntilIdle()

            val content = assertIs<SessionUiState.Content>(viewModel.uiState.value)
            assertNull(content.failure)
            assertNull(content.unsentAnswer)
            assertEquals(emptyList(), events)
        }

    @Test
    fun aBlockedOrUnusableReply_letsADifferentAnswerBeSent() =
        runTest(dispatcher) {
            val blocked = Result.failure<TutorReply>(TutorException(TutorError.Blocked))
            val provider = FakeTutorProvider(mutableListOf(opening, blocked, reply()))
            val viewModel = viewModel(provider)
            opened(viewModel)
            viewModel.onSend("blocked answer")
            advanceUntilIdle()
            val failed = assertIs<SessionUiState.Content>(viewModel.uiState.value)
            assertEquals(SessionFailure.BLOCKED, failed.failure)

            viewModel.onSend("new answer")
            advanceUntilIdle()

            assertNull(assertIs<SessionUiState.Content>(viewModel.uiState.value).failure)
            val history = provider.requests.last().history.map { it.text }
            assertEquals("new answer", history.last())
            assertEquals(false, "blocked answer" in history)
        }

    @Test
    fun aRestoreThatCannotRead_keepsTheSession_andRetryShowsItWithoutACall() =
        runTest(dispatcher) {
            val savedState = SavedStateHandle()
            opened(viewModel(repository, FakeTutorProvider(mutableListOf(opening)), savedState))
            val tracker = AppOpenTracker(FakePracticeClock())
            val provider = FakeTutorProvider(mutableListOf())
            val restored = viewModel(repository, provider, savedState, tracker)
            repository.failReads = true
            restored.start(options)
            advanceUntilIdle()
            assertEquals(SessionUiState.OpenFailed(), restored.uiState.value)

            repository.failReads = false
            restored.onRetry()
            advanceUntilIdle()

            assertIs<SessionUiState.Content>(restored.uiState.value)
            assertEquals(0, provider.requests.size)
            assertNull(tracker.pending)
        }

    @Test
    fun retryAfterUnreadableRestore_whenStillUnreadable_staysOpenFailedWithoutCallingTutor() =
        runTest(dispatcher) {
            val savedState = SavedStateHandle()
            opened(viewModel(repository, FakeTutorProvider(mutableListOf(opening)), savedState))
            val provider = FakeTutorProvider(mutableListOf(opening))
            val restored = viewModel(repository, provider, savedState)
            repository.failReads = true
            restored.start(options)
            advanceUntilIdle()

            restored.onRetry()
            advanceUntilIdle()

            assertEquals(SessionUiState.OpenFailed(), restored.uiState.value)
            assertEquals(0, provider.requests.size)
        }

    @Test
    fun retryAfterUnreadableRestore_ofALeftSession_startsOver() =
        runTest(dispatcher) {
            val savedState = SavedStateHandle()
            opened(viewModel(repository, FakeTutorProvider(mutableListOf(opening)), savedState))
            repository.markLeft()
            val provider = FakeTutorProvider(mutableListOf(opening))
            val restored = viewModel(repository, provider, savedState)
            repository.failReads = true
            restored.start(options)
            advanceUntilIdle()

            repository.failReads = false
            restored.onRetry()
            advanceUntilIdle()

            assertIs<SessionUiState.Content>(restored.uiState.value)
            assertEquals(2, repository.createdSessions)
            assertEquals(1, provider.requests.size)
        }

    @Test
    fun retryAfterUnreadableRestore_ofAnEmptyActiveSession_consumesThePendingOpen() =
        runTest(dispatcher) {
            val savedState = SavedStateHandle()
            val initial = viewModel(repository, FakeTutorProvider(mutableListOf(failure)), savedState)
            initial.start(options)
            advanceUntilIdle()
            val tracker = AppOpenTracker(FakePracticeClock())
            val provider = FakeTutorProvider(mutableListOf(opening))
            val restored = viewModel(repository, provider, savedState, tracker)
            repository.failReads = true
            restored.start(options)
            advanceUntilIdle()

            repository.failReads = false
            restored.onRetry()
            advanceUntilIdle()

            assertIs<SessionUiState.Content>(restored.uiState.value)
            assertEquals(1, repository.createdSessions)
            assertNull(tracker.pending)
        }

    @Test
    fun aStoreFailureUnderBlocked_keepsBlocked_andRetryClearsUnsentAnswer() =
        runTest(dispatcher) {
            val blocked = Result.failure<TutorReply>(TutorException(TutorError.Blocked))
            val provider = FakeTutorProvider(mutableListOf(opening, blocked, reply()))
            val viewModel = viewModel(provider)
            opened(viewModel)
            viewModel.onSend("blocked answer")
            advanceUntilIdle()

            repository.failStoreUserMessage = true
            viewModel.onSend("replacement")
            advanceUntilIdle()
            val afterStoreFail = assertIs<SessionUiState.Content>(viewModel.uiState.value)
            assertEquals(SessionFailure.BLOCKED, afterStoreFail.failure)
            assertEquals("replacement", afterStoreFail.unsentAnswer)

            provider.gate = CompletableDeferred()
            viewModel.onRetry()
            val retrying = assertIs<SessionUiState.Content>(viewModel.uiState.value)
            assertNull(retrying.unsentAnswer)
            provider.gate?.complete(Unit)
            advanceUntilIdle()
        }

    @Test
    fun startingASession_waitsForAnInFlightLeaveToFinishFirst() =
        runTest(dispatcher) {
            val clock = FakePracticeClock()
            val tracker = AppOpenTracker(clock)
            val scope = CoroutineScope(dispatcher)
            val leave = LeaveSessionUseCase(repository, clock, scope, tracker)
            val first =
                viewModel(repository, FakeTutorProvider(mutableListOf(opening)), tracker = tracker, leave = leave)
            opened(first)
            val gate = CompletableDeferred<Unit>()
            repository.leaveGate = gate
            first.onCleared()

            val second =
                viewModel(repository, FakeTutorProvider(mutableListOf(opening)), tracker = tracker, leave = leave)
            second.start(options)
            advanceUntilIdle()
            assertEquals(1, repository.createdSessions)

            gate.complete(Unit)
            advanceUntilIdle()

            assertEquals(listOf(1L), repository.leftSessionIds)
            assertEquals(2, repository.createdSessions)
        }

    @Test
    fun aRestoredLeftSession_startsOver() =
        runTest(dispatcher) {
            val savedState = SavedStateHandle()
            opened(viewModel(repository, FakeTutorProvider(mutableListOf(opening)), savedState))
            repository.markLeft()
            val provider = FakeTutorProvider(mutableListOf(opening))

            viewModel(repository, provider, savedState).start(options)
            advanceUntilIdle()

            assertEquals(2, repository.createdSessions)
            assertEquals(true, provider.requests.isNotEmpty())
        }

    @Test
    fun aReturnToAScreenWithoutASend_isNotCreditedToTheNextSession() =
        runTest(dispatcher) {
            val tracker = AppOpenTracker(FakePracticeClock())
            val provider = FakeTutorProvider(mutableListOf(opening))
            val viewModel = viewModel(repository, provider, SavedStateHandle(), tracker)
            opened(viewModel)

            tracker.onBackground()
            tracker.onForeground()
            viewModel.onCleared()

            assertNull(tracker.pending)
        }

    @Test
    fun aReturnToAFailedOpening_isNotCreditedToTheNextSession() =
        runTest(dispatcher) {
            val tracker = AppOpenTracker(FakePracticeClock())
            val provider = FakeTutorProvider(mutableListOf(failure, opening))
            val viewModel = viewModel(repository, provider, SavedStateHandle(), tracker)
            viewModel.start(options)
            advanceUntilIdle()

            tracker.onBackground()
            tracker.onForeground()
            viewModel.onRetry()
            advanceUntilIdle()

            assertNull(tracker.pending)
        }

    @Test
    fun aFailedSuggestionCall_stillAddsItsTokens() =
        runTest(dispatcher) {
            val all = listOf("1", "2", "3", "4").map { grade(it, true) }
            val provider = FakeTutorProvider(mutableListOf(opening, reply(grades = all)))
            provider.suggestions =
                Result.failure(TutorException(TutorError.Malformed, TokenUsage(5, 6)))
            val viewModel = viewModel(provider)
            opened(viewModel)

            viewModel.onSend("answers")
            advanceUntilIdle()

            assertEquals(listOf(TokenUsage(5, 6)), repository.addedTokens)
        }

    @Test
    fun suggestionTokens_areAddedEvenWhenTheChipsCannotBeSaved() =
        runTest(dispatcher) {
            val all = listOf("1", "2", "3", "4").map { grade(it, true) }
            val provider = FakeTutorProvider(mutableListOf(opening, reply(grades = all)))
            provider.suggestions =
                Result.success(Suggestions(listOf("Reisen"), emptyList(), TokenUsage(3, 4)))
            suggestionRepository.failSave = true
            val viewModel = viewModel(provider)
            opened(viewModel)

            viewModel.onSend("answers")
            advanceUntilIdle()

            assertEquals(listOf(TokenUsage(3, 4)), repository.addedTokens)
        }
}

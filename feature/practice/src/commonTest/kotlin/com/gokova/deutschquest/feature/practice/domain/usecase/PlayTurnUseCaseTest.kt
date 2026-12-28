package com.gokova.deutschquest.feature.practice.domain.usecase

import com.gokova.deutschquest.core.ai.domain.PracticeData
import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.ReplyGrade
import com.gokova.deutschquest.core.ai.domain.ReplyItem
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TokenUsage
import com.gokova.deutschquest.core.ai.domain.TutorError
import com.gokova.deutschquest.core.ai.domain.TutorException
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.feature.practice.domain.TurnPolicy
import com.gokova.deutschquest.feature.practice.domain.model.TurnFailure
import com.gokova.deutschquest.feature.practice.domain.model.TurnOutcome
import com.gokova.deutschquest.feature.practice.fake.FakePracticeClock
import com.gokova.deutschquest.feature.practice.fake.FakeSessionRepository
import com.gokova.deutschquest.feature.practice.fake.FakeTutorProvider
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class PlayTurnUseCaseTest {
    private val options =
        SessionOptions(levels = listOf(Level.A1), itemCount = 2, mode = PracticeMode.STANDARD)

    private fun openingReply(count: Int = 2) =
        TutorReply(
            text = "go",
            pinned = "text",
            topic = "topic",
            targetWords = listOf("word"),
            items = (1..count).map { ReplyItem(it.toString(), Level.A1) },
            grades = emptyList(),
            words = emptyList(),
            usage = TokenUsage(10, 20),
        )

    @Test
    fun invoke_openingTurn_neverStoresASyntheticUserMessage() =
        runTest {
            val repository = FakeSessionRepository(options)
            val provider = FakeTutorProvider(mutableListOf(Result.success(openingReply())))
            val useCase = PlayTurnUseCase(repository, provider, TurnPolicy(), FakePracticeClock())

            val outcome = useCase(1L, answer = null)

            assertIs<TurnOutcome.Applied>(outcome)
            assertTrue(repository.storedUserMessages.isEmpty())
        }

    @Test
    fun invoke_withAnAnswer_storesItBeforeCallingTheProvider() =
        runTest {
            val repository = FakeSessionRepository(options)
            val failure = Result.failure<TutorReply>(TutorException(TutorError.Network))
            val provider = FakeTutorProvider(mutableListOf(failure, failure))
            val useCase = PlayTurnUseCase(repository, provider, TurnPolicy(), FakePracticeClock())

            var storedAtCallTime = emptyList<String>()
            provider.onReply = { storedAtCallTime = repository.storedUserMessages.toList() }

            useCase(1L, answer = "my answer")
            assertEquals(listOf("my answer"), storedAtCallTime)
            useCase(1L, answer = "my answer")

            assertEquals(
                "my answer",
                provider.requests
                    .first()
                    .history
                    .last()
                    .text,
            )
            assertEquals(listOf("my answer"), repository.storedUserMessages)
        }

    @Test
    fun invoke_onALaterTurn_sendsTheExerciseAndTheOpenItemIds() =
        runTest {
            val repository = FakeSessionRepository(options)
            val failure = Result.failure<TutorReply>(TutorException(TutorError.Network))
            val provider = FakeTutorProvider(mutableListOf(Result.success(openingReply()), failure))
            val useCase = PlayTurnUseCase(repository, provider, TurnPolicy(), FakePracticeClock())
            useCase(1L, answer = null)

            useCase(1L, answer = "1: a")

            val tutorTurn =
                provider.requests
                    .last()
                    .history
                    .first()
                    .text
            assertTrue(tutorTurn.contains("Exercise:\ntext"))
            assertTrue(tutorTurn.contains("Item ids still open: 1, 2."))
        }

    @Test
    fun invoke_retriesOnceOnAMalformedReply_thenSucceeds() =
        runTest {
            val repository = FakeSessionRepository(options)
            val provider =
                FakeTutorProvider(
                    mutableListOf(
                        Result.failure(TutorException(TutorError.Malformed)),
                        Result.success(openingReply()),
                    ),
                )
            val useCase = PlayTurnUseCase(repository, provider, TurnPolicy(), FakePracticeClock())

            val outcome = useCase(1L, answer = null)

            assertIs<TurnOutcome.Applied>(outcome)
            assertEquals(2, provider.requests.size)
        }

    @Test
    fun invoke_failsAfterTwoMalformedReplies() =
        runTest {
            val repository = FakeSessionRepository(options)
            val malformed = Result.failure<TutorReply>(TutorException(TutorError.Malformed))
            val provider = FakeTutorProvider(mutableListOf(malformed, malformed))
            val useCase = PlayTurnUseCase(repository, provider, TurnPolicy(), FakePracticeClock())

            val outcome = useCase(1L, answer = null)

            assertEquals(TurnOutcome.Failed(TurnFailure.MALFORMED), outcome)
        }

    @Test
    fun invoke_retriesOnceOnAPolicyReject_thenSucceeds() =
        runTest {
            val repository = FakeSessionRepository(options)
            val provider =
                FakeTutorProvider(
                    mutableListOf(
                        Result.success(openingReply(count = 1)),
                        Result.success(openingReply(count = 2)),
                    ),
                )
            val useCase = PlayTurnUseCase(repository, provider, TurnPolicy(), FakePracticeClock())

            val outcome = useCase(1L, answer = null)

            assertIs<TurnOutcome.Applied>(outcome)
        }

    @Test
    fun invoke_mapsNetworkFailure_withNoRetry() =
        runTest {
            val repository = FakeSessionRepository(options)
            val provider =
                FakeTutorProvider(mutableListOf(Result.failure(TutorException(TutorError.Network))))
            val useCase = PlayTurnUseCase(repository, provider, TurnPolicy(), FakePracticeClock())

            val outcome = useCase(1L, answer = null)

            assertEquals(TurnOutcome.Failed(TurnFailure.NETWORK), outcome)
            assertEquals(1, provider.requests.size)
        }

    @Test
    fun invoke_mapsASaveFailure_toSaveFailed() =
        runTest {
            val repository = FakeSessionRepository(options, failApplyTutorTurn = true)
            val provider = FakeTutorProvider(mutableListOf(Result.success(openingReply())))
            val useCase = PlayTurnUseCase(repository, provider, TurnPolicy(), FakePracticeClock())

            val outcome = useCase(1L, answer = null)

            assertEquals(TurnOutcome.Failed(TurnFailure.SAVE_FAILED), outcome)
        }

    @Test
    fun invoke_marksApplied_asFinished_whenTheLastGradeCompletesTheLedger() =
        runTest {
            val repository = FakeSessionRepository(options)
            val provider = FakeTutorProvider(mutableListOf(Result.success(openingReply())))
            val useCase = PlayTurnUseCase(repository, provider, TurnPolicy(), FakePracticeClock())
            useCase(1L, answer = null)

            val gradeBoth =
                TutorReply(
                    text = "done",
                    pinned = "",
                    topic = "",
                    targetWords = emptyList(),
                    items = emptyList(),
                    grades =
                        listOf(
                            ReplyGrade("1", true, null, "a", "a", "ok", null),
                            ReplyGrade("2", true, null, "b", "b", "ok", null),
                        ),
                    words = emptyList(),
                    usage = TokenUsage(0, 0),
                )
            val provider2 = FakeTutorProvider(mutableListOf(Result.success(gradeBoth)))
            val useCase2 = PlayTurnUseCase(repository, provider2, TurnPolicy(), FakePracticeClock())

            val outcome = useCase2(1L, answer = "1: a, 2: b")

            assertEquals(TurnOutcome.Applied, outcome)
            assertTrue(repository.snapshot.isFinished)
        }

    @Test
    fun invoke_missingSessionOrStoreFailureOrFinished_returnsSaveFailedWithoutCallingProvider() =
        runTest {
            val noProvider = FakeTutorProvider(mutableListOf())
            val missingRepo = FakeSessionRepository(options, missingSession = true)
            assertEquals(
                TurnOutcome.Failed(TurnFailure.SAVE_FAILED),
                PlayTurnUseCase(
                    missingRepo,
                    noProvider,
                    TurnPolicy(),
                    FakePracticeClock(),
                )(1L, "ans"),
            )
            assertTrue(missingRepo.storedUserMessages.isEmpty())

            val failStoreRepo = FakeSessionRepository(options, failStoreUserMessage = true)
            assertEquals(
                TurnOutcome.Failed(TurnFailure.SAVE_FAILED),
                PlayTurnUseCase(
                    failStoreRepo,
                    noProvider,
                    TurnPolicy(),
                    FakePracticeClock(),
                )(1L, "ans"),
            )

            val finishedRepo = FakeSessionRepository(options)
            val finProvider = FakeTutorProvider(mutableListOf(Result.success(openingReply())))
            PlayTurnUseCase(finishedRepo, finProvider, TurnPolicy(), FakePracticeClock())(1L, null)
            val gradeAll =
                openingReply(count = 0).copy(
                    items = emptyList(),
                    grades =
                        listOf(
                            ReplyGrade("1", true, null, "a", "a", "ok", null),
                            ReplyGrade("2", true, null, "b", "b", "ok", null),
                        ),
                )
            PlayTurnUseCase(
                finishedRepo,
                FakeTutorProvider(mutableListOf(Result.success(gradeAll))),
                TurnPolicy(),
                FakePracticeClock(),
            )(1L, "1: a, 2: b")
            assertEquals(
                TurnOutcome.Failed(TurnFailure.SAVE_FAILED),
                PlayTurnUseCase(
                    finishedRepo,
                    noProvider,
                    TurnPolicy(),
                    FakePracticeClock(),
                )(1L, "extra"),
            )
            assertTrue(noProvider.requests.isEmpty())
        }

    @Test
    fun invoke_afterTwoPolicyRejects_returnsMalformed_andMapsOtherFailuresOnce() =
        runTest {
            val repo = FakeSessionRepository(options)
            val bad = Result.success(openingReply(count = 1))
            val rejectProvider = FakeTutorProvider(mutableListOf(bad, bad))
            assertEquals(
                TurnOutcome.Failed(TurnFailure.MALFORMED),
                PlayTurnUseCase(repo, rejectProvider, TurnPolicy(), FakePracticeClock())(1L, null),
            )
            assertEquals(2, rejectProvider.requests.size)

            val cases =
                listOf(
                    TutorError.RateLimited to TurnFailure.RATE_LIMITED,
                    TutorError.InvalidKey to TurnFailure.INVALID_KEY,
                    TutorError.ModelRetired to TurnFailure.MODEL_RETIRED,
                    TutorError.Blocked to TurnFailure.BLOCKED,
                    TutorError.Unavailable to TurnFailure.UNAVAILABLE,
                )
            for ((error, expected) in cases) {
                val p = FakeTutorProvider(mutableListOf(Result.failure(TutorException(error))))
                assertEquals(
                    TurnOutcome.Failed(expected),
                    PlayTurnUseCase(repo, p, TurnPolicy(), FakePracticeClock())(1L, null),
                )
                assertEquals(1, p.requests.size)
            }
        }

    @Test
    fun invoke_forwardsPracticeData_andUpdatesOpenGradedIdsAcrossPartialTurns() =
        runTest {
            val expectedData =
                PracticeData(recentTopics = listOf("Kino"), recentTargetWords = listOf("der Film"))
            val repo = FakeSessionRepository(options, practiceData = expectedData)
            val partialGrade =
                openingReply(count = 0).copy(
                    items = emptyList(),
                    grades = listOf(ReplyGrade("1", true, null, "a", "a", "ok", null)),
                )
            val networkFail = Result.failure<TutorReply>(TutorException(TutorError.Network))
            val provider =
                FakeTutorProvider(
                    mutableListOf(
                        Result.success(openingReply()),
                        Result.success(partialGrade),
                        networkFail,
                    ),
                )
            val useCase = PlayTurnUseCase(repo, provider, TurnPolicy(), FakePracticeClock())

            useCase(1L, null)
            assertEquals(expectedData, provider.requests.last().practiceData)
            useCase(1L, "1: a")
            assertTrue(!repo.snapshot.isFinished)
            useCase(1L, "2: b")

            val tutorTurn =
                provider.requests
                    .last()
                    .history
                    .first()
                    .text
            assertTrue(tutorTurn.contains("Item ids still open: 2."))
            assertTrue(tutorTurn.contains("Item ids already graded: 1."))
        }

    @Test
    fun invoke_addsTheTokensOfEveryAttemptThatCommittedNothing() =
        runTest {
            val repository = FakeSessionRepository(options)
            val billed = TutorException(TutorError.Malformed, TokenUsage(3, 4))
            val provider =
                FakeTutorProvider(
                    mutableListOf(Result.failure(billed), Result.success(openingReply(count = 1))),
                )
            val useCase = PlayTurnUseCase(repository, provider, TurnPolicy(), FakePracticeClock())

            val outcome = useCase(1L, answer = null)

            assertEquals(TurnOutcome.Failed(TurnFailure.MALFORMED), outcome)
            assertEquals(listOf(TokenUsage(3, 4), TokenUsage(10, 20)), repository.addedTokens)
        }

    @Test
    fun invoke_addsTheTokensOfAReplyThatCouldNotBeSaved() =
        runTest {
            val repository = FakeSessionRepository(options, failApplyTutorTurn = true)
            val provider = FakeTutorProvider(mutableListOf(Result.success(openingReply())))
            val useCase = PlayTurnUseCase(repository, provider, TurnPolicy(), FakePracticeClock())

            useCase(1L, answer = null)

            assertEquals(listOf(TokenUsage(10, 20)), repository.addedTokens)
        }

    @Test
    fun invoke_recordsAUserAction_onRetryAndOnAnAlreadyStoredAnswer() =
        runTest {
            val repository = FakeSessionRepository(options)
            val failure = Result.failure<TutorReply>(TutorException(TutorError.Network))
            val provider = FakeTutorProvider(mutableListOf(failure, failure, failure))
            val useCase = PlayTurnUseCase(repository, provider, TurnPolicy(), FakePracticeClock())

            useCase(1L, answer = "my answer")
            assertEquals(0, repository.recordedActions)
            useCase(1L, answer = null)
            useCase(1L, answer = "my answer")

            assertEquals(2, repository.recordedActions)
        }
}

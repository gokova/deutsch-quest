package com.gokova.deutschquest.feature.practice.domain.usecase

import com.gokova.deutschquest.core.ai.domain.PracticeData
import com.gokova.deutschquest.core.ai.domain.TokenUsage
import com.gokova.deutschquest.core.ai.domain.TutorError
import com.gokova.deutschquest.core.ai.domain.TutorException
import com.gokova.deutschquest.core.ai.domain.TutorProvider
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.ai.domain.TutorRequest
import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import com.gokova.deutschquest.feature.practice.domain.PracticeClock
import com.gokova.deutschquest.feature.practice.domain.TurnPolicy
import com.gokova.deutschquest.feature.practice.domain.model.LedgerSnapshot
import com.gokova.deutschquest.feature.practice.domain.model.SessionMessage
import com.gokova.deutschquest.feature.practice.domain.model.SessionSnapshot
import com.gokova.deutschquest.feature.practice.domain.model.SessionStatus
import com.gokova.deutschquest.feature.practice.domain.model.TurnFailure
import com.gokova.deutschquest.feature.practice.domain.model.TurnOutcome
import com.gokova.deutschquest.feature.practice.domain.model.TurnPolicyResult
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository
import kotlinx.coroutines.CancellationException

/**
 * The one turn pipeline (AD-21). The only caller of [TutorProvider.reply]; the ViewModel sees
 * only [TurnOutcome]. [answer] is null for the opening turn (AD-23's synthetic start is added
 * inside `:core:ai`, never stored here).
 */
class PlayTurnUseCase(
    private val sessionRepository: SessionRepository,
    private val tutorProvider: TutorProvider,
    private val turnPolicy: TurnPolicy,
    private val clock: PracticeClock,
) {
    suspend operator fun invoke(
        sessionId: Long,
        answer: String?,
    ): TurnOutcome {
        val initial = safeRepo { sessionRepository.getSnapshot(sessionId) }
        val snapshot =
            when {
                initial == null || initial.status != SessionStatus.ACTIVE -> null
                answer != null -> storeAnswer(sessionId, initial, answer)
                else -> initial.also { recordUserAction(sessionId) }
            }
        return if (snapshot == null) {
            TurnOutcome.Failed(TurnFailure.SAVE_FAILED)
        } else {
            playUntilResolved(sessionId, snapshot)
        }
    }

    /**
     * AD-18: the answer is stored before the provider is ever called, so it survives a failed
     * call. Sending the same answer again after a failure does not store it twice.
     */
    private suspend fun storeAnswer(
        sessionId: Long,
        snapshot: SessionSnapshot,
        answer: String,
    ): SessionSnapshot? {
        val last = snapshot.messages.lastOrNull()
        val alreadyStored = last?.role == TutorTurnRole.USER && last.text == answer
        if (alreadyStored) {
            recordUserAction(sessionId)
            return snapshot
        }
        return safeRepo {
            sessionRepository.storeUserMessage(sessionId, answer, clock.nowMillis())
            snapshot.copy(messages = snapshot.messages + SessionMessage(TutorTurnRole.USER, answer))
        }
    }

    /** A Retry or the opening itself counts towards active time (AD-14). */
    private suspend fun recordUserAction(sessionId: Long) {
        safeRepo { sessionRepository.recordUserAction(sessionId, clock.nowMillis()) }
    }

    /** Billed tokens of an attempt that committed no turn (E01-REQ-52). */
    private suspend fun recordTokens(
        sessionId: Long,
        usage: TokenUsage,
    ) {
        safeRepo { sessionRepository.addTokens(sessionId, usage) }
    }

    private suspend fun <T> safeRepo(block: suspend () -> T): T? =
        try {
            block()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            null
        }

    private suspend fun playUntilResolved(
        sessionId: Long,
        snapshot: SessionSnapshot,
    ): TurnOutcome {
        val practiceData =
            safeRepo { sessionRepository.recentPracticeData(snapshot.exerciseType, sessionId) }
        var resolved: TurnOutcome = TurnOutcome.Failed(TurnFailure.SAVE_FAILED)
        if (practiceData != null) {
            val request = buildRequest(snapshot, practiceData)
            var attemptOutcome: TurnOutcome? = null
            repeat(MAX_VALIDATION_ATTEMPTS) {
                // A Malformed reply or a policy reject: retry once more, then give up.
                if (attemptOutcome == null) {
                    attemptOutcome = runOneAttempt(sessionId, snapshot, request)
                }
            }
            resolved = attemptOutcome ?: TurnOutcome.Failed(TurnFailure.MALFORMED)
        }
        return resolved
    }

    /** Null means "retry the call again"; non-null is the final [TurnOutcome]. */
    private suspend fun runOneAttempt(
        sessionId: Long,
        snapshot: SessionSnapshot,
        request: TutorRequest,
    ): TurnOutcome? {
        val result = tutorProvider.reply(request)
        val reply = result.getOrNull()
        return if (reply == null) {
            (result.exceptionOrNull() as? TutorException)?.usage?.let {
                recordTokens(sessionId, it)
            }
            mapProviderFailure(result)
        } else {
            validateAndSave(sessionId, snapshot, reply)
        }
    }

    private fun mapProviderFailure(result: Result<TutorReply>): TurnOutcome? {
        val error = (result.exceptionOrNull() as? TutorException)?.error ?: TutorError.Network
        return if (error == TutorError.Malformed) {
            null
        } else {
            TurnOutcome.Failed(error.toTurnFailure())
        }
    }

    private suspend fun validateAndSave(
        sessionId: Long,
        snapshot: SessionSnapshot,
        reply: TutorReply,
    ): TurnOutcome? {
        val ledger =
            LedgerSnapshot(
                items = snapshot.items,
                gradedItemIds = snapshot.grades.map { it.itemId }.toSet(),
            )
        val policyResult = turnPolicy.validate(ledger, snapshot.options, reply)
        val accepted = policyResult as? TurnPolicyResult.Accept
        return if (accepted == null) {
            recordTokens(sessionId, reply.usage)
            null
        } else {
            val saved =
                sessionRepository.applyTutorTurn(
                    sessionId,
                    reply,
                    accepted.changes,
                    clock.nowMillis(),
                )
            if (saved.isSuccess) {
                TurnOutcome.Applied
            } else {
                recordTokens(sessionId, reply.usage)
                TurnOutcome.Failed(TurnFailure.SAVE_FAILED)
            }
        }
    }

    private fun buildRequest(
        snapshot: SessionSnapshot,
        practiceData: PracticeData,
    ): TutorRequest =
        TutorRequest(
            exerciseType = snapshot.exerciseType,
            options = snapshot.options,
            practiceData = practiceData,
            tutorLanguage = snapshot.tutorLanguage,
            history = snapshot.toHistory(),
        )

    private companion object {
        const val MAX_VALIDATION_ATTEMPTS = 2
    }
}

private fun TutorError.toTurnFailure(): TurnFailure =
    when (this) {
        TutorError.Network -> TurnFailure.NETWORK
        TutorError.Unavailable -> TurnFailure.UNAVAILABLE
        TutorError.RateLimited -> TurnFailure.RATE_LIMITED
        TutorError.InvalidKey -> TurnFailure.INVALID_KEY
        TutorError.ModelRetired -> TurnFailure.MODEL_RETIRED
        TutorError.Malformed -> TurnFailure.MALFORMED
        TutorError.Blocked -> TurnFailure.BLOCKED
    }

package com.gokova.deutschquest.navigation.fake

import com.gokova.deutschquest.core.ai.domain.TokenUsage
import com.gokova.deutschquest.feature.practice.domain.model.AppOpen
import com.gokova.deutschquest.feature.practice.domain.model.CreatedSession
import com.gokova.deutschquest.core.ai.domain.PracticeData
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.feature.practice.domain.model.LedgerItem
import com.gokova.deutschquest.feature.practice.domain.model.SessionMessage
import com.gokova.deutschquest.feature.practice.domain.model.SessionSnapshot
import com.gokova.deutschquest.feature.practice.domain.model.SessionStatus
import com.gokova.deutschquest.feature.practice.domain.model.TurnChanges
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository

/**
 * In-memory [SessionRepository] for navigation tests; set [returnNullSnapshot] to simulate open
 * failure.
 */
class FakeSessionRepository(
    private val returnNullSnapshot: Boolean = false,
) : SessionRepository {
    private var snapshot: SessionSnapshot? = null

    val createdOptions = mutableListOf<SessionOptions>()
    var latest: SessionOptions? = null
    var leftAnother = false
    var failApplyTutorTurn = false

    override suspend fun createSession(
        exerciseType: ExerciseType,
        options: SessionOptions,
        tutorLanguage: TutorLanguage,
        open: AppOpen?,
        now: Long,
    ): CreatedSession {
        createdOptions.add(options)
        latest = options
        if (!returnNullSnapshot) {
            snapshot =
                SessionSnapshot(
                    id = 1L,
                    exerciseType = exerciseType,
                    status = SessionStatus.ACTIVE,
                    options = options,
                    tutorLanguage = tutorLanguage,
                    pinnedText = "",
                    messages = emptyList(),
                    items = emptyList(),
                    grades = emptyList(),
                )
        }
        return CreatedSession(1L, leftAnother)
    }

    override suspend fun recordUserAction(
        sessionId: Long,
        now: Long,
    ) = Unit

    var leftSessions = 0
        private set

    override suspend fun leaveSession(
        sessionId: Long,
        now: Long,
    ) {
        leftSessions++
    }

    override suspend fun latestOptions(exerciseType: ExerciseType): SessionOptions? = latest

    override suspend fun addTokens(
        sessionId: Long,
        usage: TokenUsage,
    ) = Unit

    override suspend fun getSnapshot(sessionId: Long): SessionSnapshot? =
        if (returnNullSnapshot) null else snapshot

    override suspend fun storeUserMessage(
        sessionId: Long,
        text: String,
        now: Long,
    ) {
        snapshot =
            snapshot?.let {
                it.copy(messages = it.messages + SessionMessage(TutorTurnRole.USER, text))
            }
    }

    override suspend fun applyTutorTurn(
        sessionId: Long,
        reply: TutorReply,
        changes: TurnChanges,
        now: Long,
    ): Result<Unit> {
        if (failApplyTutorTurn) return Result.failure(Exception("save failed"))
        snapshot =
            snapshot?.let {
                it.copy(
                    pinnedText = reply.pinned.ifBlank { it.pinnedText },
                    status = if (changes.finished) SessionStatus.FINISHED else it.status,
                    messages = it.messages + SessionMessage(TutorTurnRole.TUTOR, reply.text),
                    items =
                        it.items + changes.newItems.map { item -> LedgerItem(item.id, item.level) },
                )
            }
        return Result.success(Unit)
    }

    override suspend fun recentPracticeData(
        exerciseType: ExerciseType,
        currentSessionId: Long,
        limit: Int,
    ): PracticeData = PracticeData()
}

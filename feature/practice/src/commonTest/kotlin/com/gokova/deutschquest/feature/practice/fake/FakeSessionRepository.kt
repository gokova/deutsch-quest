package com.gokova.deutschquest.feature.practice.fake

import com.gokova.deutschquest.core.ai.domain.TokenUsage
import com.gokova.deutschquest.feature.practice.domain.model.AppOpen
import com.gokova.deutschquest.feature.practice.domain.model.CreatedSession
import com.gokova.deutschquest.core.ai.domain.PracticeData
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.feature.practice.domain.model.GradedItemRecord
import com.gokova.deutschquest.feature.practice.domain.model.LedgerItem
import com.gokova.deutschquest.feature.practice.domain.model.SessionMessage
import com.gokova.deutschquest.feature.practice.domain.model.SessionSnapshot
import com.gokova.deutschquest.feature.practice.domain.model.SessionStatus
import com.gokova.deutschquest.feature.practice.domain.model.TurnChanges
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository
import kotlinx.coroutines.CompletableDeferred

/** In-memory [SessionRepository] for use-case and ViewModel tests. One session at a time. */
class FakeSessionRepository(
    options: SessionOptions,
    var failApplyTutorTurn: Boolean = false,
    var failStoreUserMessage: Boolean = false,
    var missingSession: Boolean = false,
    var practiceData: PracticeData = PracticeData(),
) : SessionRepository {
    data class CreatedSessionArgs(
        val exerciseType: ExerciseType,
        val options: SessionOptions,
        val tutorLanguage: TutorLanguage,
        val open: AppOpen?,
    )

    var failCreateSession = false
    var failReads = false
    var createdSessions = 0
        private set
    var createGate: CompletableDeferred<Unit>? = null
    var leaveGate: CompletableDeferred<Unit>? = null

    /** When set, the first read after a saved turn finds nothing. */
    var loseReadAfterApply = false
    private var loseNextRead = false

    var lastCreatedArgs: CreatedSessionArgs? = null
        private set

    var snapshot =
        SessionSnapshot(
            id = 1L,
            exerciseType = ExerciseType.LUECKENTEXT,
            status = SessionStatus.ACTIVE,
            options = options,
            tutorLanguage = TutorLanguage.ENGLISH,
            pinnedText = "",
            messages = emptyList(),
            items = emptyList(),
            grades = emptyList(),
        )
        private set

    val storedUserMessages = mutableListOf<String>()

    override suspend fun createSession(
        exerciseType: ExerciseType,
        options: SessionOptions,
        tutorLanguage: TutorLanguage,
        open: AppOpen?,
        now: Long,
    ): CreatedSession {
        createGate?.await()
        if (failCreateSession) error("create failed")
        createdSessions++
        lastCreatedArgs = CreatedSessionArgs(exerciseType, options, tutorLanguage, open)
        snapshot =
            snapshot.copy(
                status = SessionStatus.ACTIVE,
                options = options,
                tutorLanguage = tutorLanguage,
                pinnedText = "",
                messages = emptyList(),
                items = emptyList(),
                grades = emptyList(),
            )
        return CreatedSession(snapshot.id, leftAnother)
    }

    var leftAnother = false
    var latest: SessionOptions? = null
    var failLatestOptions = false
    val leftSessionIds = mutableListOf<Long>()
    val addedTokens = mutableListOf<TokenUsage>()
    val recentPracticeSessionIds = mutableListOf<Long>()

    var recordedActions = 0

    override suspend fun recordUserAction(
        sessionId: Long,
        now: Long,
    ) {
        recordedActions++
    }

    override suspend fun leaveSession(
        sessionId: Long,
        now: Long,
    ) {
        leaveGate?.await()
        leftSessionIds.add(sessionId)
        snapshot = snapshot.copy(status = SessionStatus.LEFT)
    }

    override suspend fun latestOptions(exerciseType: ExerciseType): SessionOptions? {
        if (failLatestOptions) error("read failed")
        return latest
    }

    override suspend fun addTokens(
        sessionId: Long,
        usage: TokenUsage,
    ) {
        addedTokens.add(usage)
    }

    fun markLeft() {
        snapshot = snapshot.copy(status = SessionStatus.LEFT)
    }

    override suspend fun getSnapshot(sessionId: Long): SessionSnapshot? {
        if (failReads) error("read failed")
        val lost = missingSession || loseNextRead || sessionId != snapshot.id
        loseNextRead = false
        return if (lost) null else snapshot
    }

    override suspend fun storeUserMessage(
        sessionId: Long,
        text: String,
        now: Long,
    ) {
        if (failStoreUserMessage) error("store failed")
        storedUserMessages.add(text)
        snapshot =
            snapshot.copy(messages = snapshot.messages + SessionMessage(TutorTurnRole.USER, text))
    }

    override suspend fun applyTutorTurn(
        sessionId: Long,
        reply: TutorReply,
        changes: TurnChanges,
        now: Long,
    ): Result<Unit> {
        if (failApplyTutorTurn) return Result.failure(Exception("save failed"))

        val newItems = changes.newItems.map { LedgerItem(it.id, it.level) }
        val newGrades =
            changes.newGrades.map { grade ->
                val level = (snapshot.items + newItems).first { it.id == grade.itemId }.level
                GradedItemRecord(
                    itemId = grade.itemId,
                    level = level,
                    correct = grade.correct,
                    correctAnswer = grade.correctAnswer,
                    userAnswer = grade.userAnswer,
                    reason = grade.reason,
                    mistakeCategory = grade.mistakeCategory,
                )
            }
        snapshot =
            snapshot.copy(
                messages =
                    snapshot.messages + SessionMessage(TutorTurnRole.TUTOR, reply.text, newGrades),
                items = snapshot.items + newItems,
                grades = snapshot.grades + newGrades,
                pinnedText = reply.pinned.ifEmpty { snapshot.pinnedText },
                status = if (changes.finished) SessionStatus.FINISHED else snapshot.status,
            )
        loseNextRead = loseReadAfterApply
        return Result.success(Unit)
    }

    override suspend fun recentPracticeData(
        exerciseType: ExerciseType,
        currentSessionId: Long,
        limit: Int,
    ): PracticeData {
        recentPracticeSessionIds.add(currentSessionId)
        return practiceData
    }
}

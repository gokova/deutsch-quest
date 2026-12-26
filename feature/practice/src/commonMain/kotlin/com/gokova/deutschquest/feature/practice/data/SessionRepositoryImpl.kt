package com.gokova.deutschquest.feature.practice.data

import androidx.room3.Transactor
import androidx.room3.useReaderConnection
import androidx.room3.withWriteTransaction
import com.gokova.deutschquest.core.ai.domain.PracticeData
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TokenUsage
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import com.gokova.deutschquest.core.database.AppDatabase
import com.gokova.deutschquest.core.database.entity.ExerciseItemEntity
import com.gokova.deutschquest.core.database.entity.GradedAnswerEntity
import com.gokova.deutschquest.core.database.entity.MessageEntity
import com.gokova.deutschquest.core.database.entity.SessionEntity
import com.gokova.deutschquest.core.database.entity.WordCandidateEntity
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.feature.practice.domain.model.CreatedSession
import com.gokova.deutschquest.feature.practice.domain.model.SessionSnapshot
import com.gokova.deutschquest.feature.practice.domain.model.SessionStatus
import com.gokova.deutschquest.feature.practice.domain.model.TurnChanges
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository
import kotlin.coroutines.cancellation.CancellationException

/** Entity <-> domain mapping and the one-transaction turn save (AD-3, E01-REQ-10). */
class SessionRepositoryImpl(
    private val appDatabase: AppDatabase,
) : SessionRepository {
    private val sessionDao = appDatabase.sessionDao()
    private val messageDao = appDatabase.messageDao()
    private val exerciseItemDao = appDatabase.exerciseItemDao()
    private val gradedAnswerDao = appDatabase.gradedAnswerDao()
    private val wordCandidateDao = appDatabase.wordCandidateDao()

    override suspend fun createSession(
        exerciseType: ExerciseType,
        options: SessionOptions,
        tutorLanguage: TutorLanguage,
        openKind: String,
        now: Long,
    ): CreatedSession =
        appDatabase.withWriteTransaction {
            val left = sessionDao.leaveAllActive(now)
            CreatedSession(
                id =
                    sessionDao.insert(
                        newSession(exerciseType, options, tutorLanguage, openKind, now),
                    ),
                leftAnother = left > 0,
            )
        }

    private fun newSession(
        exerciseType: ExerciseType,
        options: SessionOptions,
        tutorLanguage: TutorLanguage,
        openKind: String,
        now: Long,
    ): SessionEntity =
        SessionEntity(
        exerciseType = exerciseType.code,
        status = SessionStatus.ACTIVE.toColumn(),
        levels = options.levels.toColumn(),
        itemCount = options.itemCount,
        mode = options.mode.toColumn(),
        focus = options.focus,
        topicChoice = options.topic,
        harder = options.harder,
        tutorLanguage = tutorLanguage.code,
        topic = "",
        targetWords = "",
        pinnedText = "",
        openKind = openKind,
        openedAt = now,
        startedAt = now,
        firstQuestionAt = null,
        finishedAt = null,
        leftCount = 0,
        resumedCount = 0,
        inputTokens = 0,
        outputTokens = 0,
        activeSeconds = 0,
        lastActionAt = now,
        )

    override suspend fun leaveSession(
        sessionId: Long,
        now: Long,
    ) = sessionDao.leave(sessionId, now)

    override suspend fun latestOptions(exerciseType: ExerciseType): SessionOptions? =
        sessionDao.latest(exerciseType.code)?.toOptions()

    override suspend fun addTokens(
        sessionId: Long,
        usage: TokenUsage,
    ) = sessionDao.addTokens(sessionId, usage.inputTokens, usage.outputTokens)

    override suspend fun getSnapshot(sessionId: Long): SessionSnapshot? =
        appDatabase.useReaderConnection { transactor ->
            transactor.withTransaction(Transactor.SQLiteTransactionType.DEFERRED) {
                val session = sessionDao.get(sessionId) ?: return@withTransaction null
                toSessionSnapshot(
                    session = session,
                    messages = messageDao.forSession(sessionId),
                    items = exerciseItemDao.forSession(sessionId),
                    grades = gradedAnswerDao.forSession(sessionId),
                )
            }
        }

    override suspend fun storeUserMessage(
        sessionId: Long,
        text: String,
        now: Long,
    ) {
        appDatabase.withWriteTransaction {
            messageDao.insert(
                MessageEntity(
                    sessionId = sessionId,
                    role = TutorTurnRole.USER.toColumn(),
                    text = text,
                    createdAt = now,
                ),
            )
            sessionDao.get(sessionId)?.let { sessionDao.update(it.copy(lastActionAt = now)) }
        }
    }

    override suspend fun applyTutorTurn(
        sessionId: Long,
        reply: TutorReply,
        changes: TurnChanges,
        now: Long,
    ): Result<Unit> =
        try {
            // One Room transaction per graded turn (AD-3): message, items, grades, candidates
            // and the Session row's totals all commit together, or none of them do (INV-9).
            appDatabase.withWriteTransaction {
                val session =
                    requireNotNull(sessionDao.get(sessionId)) { "Session $sessionId not found" }
                val tutorMessageId =
                    messageDao.insert(
                        MessageEntity(
                            sessionId = sessionId,
                            role = TutorTurnRole.TUTOR.toColumn(),
                            text = reply.text,
                            createdAt = now,
                        ),
                    )
                if (changes.newItems.isNotEmpty()) {
                    exerciseItemDao.insertAll(
                        changes.newItems.mapIndexed { index, item ->
                            ExerciseItemEntity(sessionId, item.id, item.level.code, index)
                        },
                    )
                }
                if (changes.newGrades.isNotEmpty()) {
                    gradedAnswerDao.insertAll(
                        changes.newGrades.map { grade ->
                            GradedAnswerEntity(
                                sessionId = sessionId,
                                itemId = grade.itemId,
                                messageId = tutorMessageId,
                                correct = grade.correct,
                                score = grade.score,
                                correctAnswer = grade.correctAnswer,
                                userAnswer = grade.userAnswer,
                                reason = grade.reason,
                                mistakeCategory = grade.mistakeCategory?.code,
                            )
                        },
                    )
                }
                if (reply.words.isNotEmpty()) {
                    wordCandidateDao.insertAll(
                        reply.words.map {
                            WordCandidateEntity(
                                sessionId = sessionId,
                                normalForm = it.normalForm,
                                wordClass = it.wordClass.code,
                            )
                        },
                    )
                }
                sessionDao.update(session.withTurnApplied(reply, changes, now))
            }
            Result.success(Unit)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (expectedFailure: Exception) {
            Result.failure(expectedFailure)
        }

    override suspend fun recentPracticeData(
        exerciseType: ExerciseType,
        currentSessionId: Long,
        limit: Int,
    ): PracticeData {
        val recent = sessionDao.recent(exerciseType.code, currentSessionId, limit)
        return PracticeData(
            recentTopics = recent.map { it.topic }.filter { it.isNotBlank() }.distinct(),
            recentTargetWords =
                recent
                    .flatMap { it.targetWords.split(WORD_SEPARATOR) }
                    .filter { it.isNotBlank() }
                    .distinct(),
        )
    }

    private fun SessionEntity.withTurnApplied(
        reply: TutorReply,
        changes: TurnChanges,
        now: Long,
    ): SessionEntity {
        val setsItems = changes.newItems.isNotEmpty()
        val sanitizedWords =
            reply.targetWords
                .map { it.replace(Regex("[\\r\\n]+"), " ").trim() }
                .filter { it.isNotEmpty() }
                .joinToString(WORD_SEPARATOR)
        return copy(
            status = if (changes.finished) SessionStatus.FINISHED.toColumn() else status,
            topic = if (setsItems) reply.topic.ifBlank { topic } else topic,
            targetWords = if (setsItems) sanitizedWords.ifBlank { targetWords } else targetWords,
            pinnedText = if (setsItems) reply.pinned.ifBlank { pinnedText } else pinnedText,
            firstQuestionAt = firstQuestionAt ?: now.takeIf { setsItems },
            finishedAt = if (changes.finished) now else finishedAt,
            inputTokens = inputTokens + reply.usage.inputTokens,
            outputTokens = outputTokens + reply.usage.outputTokens,
            lastActionAt = now,
        )
    }
}

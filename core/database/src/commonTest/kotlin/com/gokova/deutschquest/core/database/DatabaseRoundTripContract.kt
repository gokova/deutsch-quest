package com.gokova.deutschquest.core.database

import com.gokova.deutschquest.core.database.entity.ExerciseItemEntity
import com.gokova.deutschquest.core.database.entity.GradedAnswerEntity
import com.gokova.deutschquest.core.database.entity.MessageEntity
import com.gokova.deutschquest.core.database.entity.SessionEntity
import com.gokova.deutschquest.core.database.entity.WordCandidateEntity
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** One row per E01 table must read back unchanged on every platform. */
abstract class DatabaseRoundTripContract {
    protected abstract fun createDatabase(): AppDatabase

    private lateinit var database: AppDatabase

    @BeforeTest
    fun openDatabase() {
        database = createDatabase()
    }

    @AfterTest
    fun closeDatabase() {
        if (::database.isInitialized) database.close()
    }

    @Test
    fun session_readsBackUnchanged() =
        runTest {
            val id = database.sessionDao().insert(session())

            assertEquals(session().copy(id = id), database.sessionDao().get(id))
        }

    @Test
    fun session_withEveryOptionalColumnSet_readsBackUnchanged() =
        runTest {
            val full =
                session().copy(
                    focus = "VERBS",
                    firstQuestionAt = 1_200L,
                    finishedAt = 1_900L,
                )

            val id = database.sessionDao().insert(full)

            assertEquals(full.copy(id = id), database.sessionDao().get(id))
        }

    @Test
    fun message_readsBackUnchanged() =
        runTest {
            val sessionId = database.sessionDao().insert(session())
            val message = MessageEntity(0, sessionId, "TUTOR", "Hallo!", 1_000L)

            val id = database.messageDao().insert(message)

            assertEquals(listOf(message.copy(id = id)), database.messageDao().forSession(sessionId))
        }

    @Test
    fun exerciseItem_readsBackUnchanged() =
        runTest {
            val sessionId = database.sessionDao().insert(session())
            val items = listOf(ExerciseItemEntity(sessionId, "1", "A2", 0))

            database.exerciseItemDao().insertAll(items)

            assertEquals(items, database.exerciseItemDao().forSession(sessionId))
        }

    @Test
    fun gradedAnswer_readsBackUnchanged() =
        runTest {
            val sessionId = database.sessionDao().insert(session())
            val answers =
                listOf(
                    GradedAnswerEntity(
                        sessionId = sessionId,
                        itemId = "1",
                        messageId = 7L,
                        correct = false,
                        score = null,
                        correctAnswer = "dem",
                        userAnswer = "den",
                        reason = "Dative after mit.",
                        mistakeCategory = "CASE",
                    ),
                )

            database.gradedAnswerDao().insertAll(answers)

            assertEquals(answers, database.gradedAnswerDao().forSession(sessionId))
        }

    @Test
    fun gradedAnswer_withScoreAndNoCategory_readsBackUnchanged() =
        runTest {
            val sessionId = database.sessionDao().insert(session())
            val answers =
                listOf(
                    GradedAnswerEntity(
                        sessionId = sessionId,
                        itemId = "2",
                        messageId = 8L,
                        correct = true,
                        score = 4,
                        correctAnswer = "dem",
                        userAnswer = "dem",
                        reason = "",
                        mistakeCategory = null,
                    ),
                )

            database.gradedAnswerDao().insertAll(answers)

            assertEquals(answers, database.gradedAnswerDao().forSession(sessionId))
        }

    @Test
    fun gradedAnswers_readBackInItemPositionOrder() =
        runTest {
            val sessionId = database.sessionDao().insert(session())
            val ids = listOf("2", "10", "1")
            database.exerciseItemDao().insertAll(
                ids.mapIndexed { index, id -> ExerciseItemEntity(sessionId, id, "A2", index) },
            )
            database.gradedAnswerDao().insertAll(
                ids.sorted().map { id ->
                    GradedAnswerEntity(sessionId, id, 1L, true, null, "dem", "dem", "", null)
                },
            )

            val read = database.gradedAnswerDao().forSession(sessionId).map { it.itemId }

            assertEquals(ids, read)
        }

    @Test
    fun wordCandidate_readsBackUnchanged() =
        runTest {
            val sessionId = database.sessionDao().insert(session())
            val candidate = WordCandidateEntity(0, sessionId, "der Tisch", "NOUN")

            database.wordCandidateDao().insertAll(listOf(candidate))

            val stored = database.wordCandidateDao().forSession(sessionId)
            assertEquals(listOf(candidate.copy(id = stored.single().id)), stored)
        }

    private fun session() =
        SessionEntity(
            exerciseType = "LUECKENTEXT",
            status = "ACTIVE",
            levels = "A2,B1",
            itemCount = 8,
            mode = "STANDARD",
            focus = null,
            topicChoice = "Travel",
            harder = false,
            tutorLanguage = "EN",
            topic = "",
            targetWords = "",
            pinnedText = "",
            openKind = "COLD",
            openedAt = 1_000L,
            startedAt = 1_100L,
            firstQuestionAt = null,
            finishedAt = null,
            leftCount = 0,
            resumedCount = 0,
            inputTokens = 0L,
            outputTokens = 0L,
            activeSeconds = 0L,
            lastActionAt = 1_100L,
        )
}

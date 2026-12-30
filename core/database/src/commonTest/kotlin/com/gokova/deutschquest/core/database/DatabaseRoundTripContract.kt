package com.gokova.deutschquest.core.database

import com.gokova.deutschquest.core.database.entity.ExerciseItemEntity
import com.gokova.deutschquest.core.database.entity.GradedAnswerEntity
import com.gokova.deutschquest.core.database.entity.MessageEntity
import com.gokova.deutschquest.core.database.entity.SessionEntity
import com.gokova.deutschquest.core.database.entity.SuggestionCacheEntity
import com.gokova.deutschquest.core.database.entity.WordCandidateEntity
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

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
            database.exerciseItemDao().insertAll(
                listOf(ExerciseItemEntity(sessionId, "1", "A2", 0)),
            )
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
            database.exerciseItemDao().insertAll(
                listOf(ExerciseItemEntity(sessionId, "2", "A2", 0)),
            )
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
    fun gradedAnswer_forAnItemTheSessionNeverSet_isRefused() =
        runTest {
            val sessionId = database.sessionDao().insert(session())
            val orphan = GradedAnswerEntity(sessionId, "9", 1L, true, null, "dem", "dem", "", null)

            assertFails { database.gradedAnswerDao().insertAll(listOf(orphan)) }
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

    @Test
    fun session_updateAndRecent_filtersOrdersAndLimits() =
        runTest {
            val blankId = database.sessionDao().insert(session().copy(openedAt = 500L, topic = ""))
            val whitespaceId =
                database.sessionDao().insert(session().copy(openedAt = 600L, topic = "   "))
            val oldId = database.sessionDao().insert(session().copy(openedAt = 100L, topic = "Old"))
            val midId = database.sessionDao().insert(session().copy(openedAt = 200L, topic = "Mid"))
            val tieId = database.sessionDao().insert(session().copy(openedAt = 200L, topic = "Tie"))
            val otherExerciseId =
                database.sessionDao().insert(
                    session().copy(exerciseType = "ESSAY", openedAt = 400L, topic = "Essay"),
                )
            val currentId =
                database.sessionDao().insert(
                    session().copy(openedAt = 300L, topic = "Current"),
                )

            val updated =
                requireNotNull(
                    database.sessionDao().get(oldId),
                ).copy(topic = "OldUpdated")
            database.sessionDao().update(updated)
            assertEquals("OldUpdated", database.sessionDao().get(oldId)?.topic)

            val recent =
                database.sessionDao().recent(
                    "LUECKENTEXT",
                    excludedId = currentId,
                    limit = 1,
                )
            assertEquals(listOf(tieId), recent.map { it.id })

            val recentTwo =
                database.sessionDao().recent(
                    "LUECKENTEXT",
                    excludedId = currentId,
                    limit = 5,
                )
            assertEquals(listOf(tieId, midId, oldId), recentTwo.map { it.id })
            assertEquals(false, blankId in recentTwo.map { it.id })
            assertEquals(false, whitespaceId in recentTwo.map { it.id })
            assertEquals(false, otherExerciseId in recentTwo.map { it.id })
        }

    @Test
    fun suggestionCache_isInsertedThenReplaced() =
        runTest {
            val dao = database.suggestionCacheDao()
            dao.upsert(SuggestionCacheEntity("LUECKENTEXT", "a\nb", "c"))
            val replaced = SuggestionCacheEntity("LUECKENTEXT", "d", "")

            dao.upsert(replaced)

            assertEquals(replaced, dao.get("LUECKENTEXT"))
        }

    @Test
    fun leavingAndCountingTokens_changeOnlyWhatTheyShould() =
        runTest {
            val dao = database.sessionDao()
            val first = dao.insert(session())
            val second = dao.insert(session().copy(openedAt = 2_000L))

            dao.leave(first, now = 3_000L)
            assertEquals(1, dao.leaveAllActive(now = 4_000L))
            dao.addTokens(second, input = 3L, output = 4L)

            assertEquals(second, dao.latest("LUECKENTEXT")?.id)
            assertEquals(3_000L, dao.get(first)?.lastActionAt)
            val last = requireNotNull(dao.get(second))
            assertEquals("LEFT", last.status)
            assertEquals(1, last.leftCount)
            assertEquals(3L, last.inputTokens)
            assertEquals(4L, last.outputTokens)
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

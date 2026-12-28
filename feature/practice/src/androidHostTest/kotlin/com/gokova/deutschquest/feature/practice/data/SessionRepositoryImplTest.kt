package com.gokova.deutschquest.feature.practice.data

import com.gokova.deutschquest.feature.practice.domain.model.AppOpen
import com.gokova.deutschquest.feature.practice.domain.model.OpenKind
import com.gokova.deutschquest.core.ai.domain.Suggestions
import com.gokova.deutschquest.feature.practice.domain.model.SessionStatus
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.ReplyGrade
import com.gokova.deutschquest.core.ai.domain.ReplyItem
import com.gokova.deutschquest.core.ai.domain.ReplyWord
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TokenUsage
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import com.gokova.deutschquest.core.database.AppDatabase
import com.gokova.deutschquest.core.database.buildAppDatabase
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.core.model.WordClass
import com.gokova.deutschquest.feature.practice.domain.model.TurnChanges
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Proves the one-transaction turn save against a real (in-memory) [AppDatabase], including
 * E01-REQ-10: a failure partway through a turn save leaves nothing from that turn committed.
 *
 * Uses an in-memory [AndroidSQLiteDriver], not the bundled driver, for the same reason as
 * `AndroidDatabaseRoundTripTest` (no loadable native SQLite library on the Android host).
 */
@RunWith(RobolectricTestRunner::class)
class SessionRepositoryImplTest {
    private val openDatabases = mutableListOf<AppDatabase>()

    private fun newDatabase(): AppDatabase =
        buildAppDatabase(
            builder =
                Room.inMemoryDatabaseBuilder<AppDatabase>(
                    RuntimeEnvironment.getApplication(),
                ),
            driver = AndroidSQLiteDriver(),
        ).also { openDatabases += it }

    @After
    fun closeDatabases() {
        openDatabases.forEach { it.close() }
        openDatabases.clear()
    }

    private val options =
        SessionOptions(levels = listOf(Level.A1), itemCount = 1, mode = PracticeMode.STANDARD)

    private fun reply(
        items: List<ReplyItem> = emptyList(),
        grades: List<ReplyGrade> = emptyList(),
        words: List<ReplyWord> = emptyList(),
        targetWords: List<String> = emptyList(),
    ) = TutorReply(
        text = "turn",
        pinned = "",
        topic = "",
        targetWords = targetWords,
        items = items,
        grades = grades,
        words = words,
        usage = TokenUsage(1, 2),
    )

    @Test
    fun applyTutorTurn_commitsTheMessageItemsAndGrades_together() =
        runTest {
            val repository = SessionRepositoryImpl(newDatabase())
            val sessionId =
                repository.createSession(
                    ExerciseType.LUECKENTEXT,
                    options,
                    TutorLanguage.ENGLISH,
                    AppOpen(OpenKind.COLD, 0L),
                    now = 0L,
                ).id

            val opening = reply(items = listOf(ReplyItem("1", Level.A1)))
            val saved =
                repository.applyTutorTurn(
                    sessionId,
                    opening,
                    TurnChanges(opening.items, emptyList(), finished = false),
                    now = 1L,
                )

            assertTrue(saved.isSuccess)
            val snapshot = requireNotNull(repository.getSnapshot(sessionId))
            assertEquals(1, snapshot.messages.size)
            assertEquals(1, snapshot.items.size)
        }

    @Test
    fun applyTutorTurn_onAConstraintFailure_leavesNothingFromThatTurnCommitted() =
        runTest {
            val database = newDatabase()
            val repository = SessionRepositoryImpl(database)
            val sessionId =
                repository.createSession(
                    ExerciseType.LUECKENTEXT,
                    options,
                    TutorLanguage.ENGLISH,
                    AppOpen(OpenKind.COLD, 0L),
                    now = 0L,
                ).id
            val opening = reply(items = listOf(ReplyItem("1", Level.A1)))
            repository.applyTutorTurn(
                sessionId,
                opening,
                TurnChanges(opening.items, emptyList(), finished = false),
                now = 1L,
            )
            val grade =
                ReplyGrade(
                    "1",
                    correct = true,
                    score = null,
                    correctAnswer = "a",
                    userAnswer = "a",
                    reason = "ok",
                    mistakeCategory = null,
                )
            val firstGrading = reply(grades = listOf(grade))
            repository.applyTutorTurn(
                sessionId,
                firstGrading,
                TurnChanges(emptyList(), listOf(grade), finished = true),
                now = 2L,
            )
            val messageCountAfterTwoTurns =
                requireNotNull(
                    repository.getSnapshot(sessionId),
                ).messages.size

            val sessionBefore = database.sessionDao().get(sessionId)

            // Grading item "1" again violates the graded_answer primary key (sessionId, itemId):
            // a real mid-transaction failure, not a pre-check.
            val duplicateGrading =
                reply(
                    grades = listOf(grade),
                    words = listOf(ReplyWord("der Tisch, -e", WordClass.NOUN)),
                )
            val result =
                repository.applyTutorTurn(
                    sessionId,
                    duplicateGrading,
                    TurnChanges(emptyList(), listOf(grade), finished = true),
                    now = 3L,
                )

            assertTrue(result.isFailure)
            val snapshot = requireNotNull(repository.getSnapshot(sessionId))
            assertEquals(messageCountAfterTwoTurns, snapshot.messages.size)
            assertEquals(1, snapshot.grades.size)
            assertTrue(database.wordCandidateDao().forSession(sessionId).isEmpty())
            assertEquals(sessionBefore, database.sessionDao().get(sessionId))
        }

    @Test
    fun aGradingTurn_keepsTheExercise_sumsTokens_finishes_andAttachesGradesToItsMessage() =
        runTest {
            val database = newDatabase()
            val repository = SessionRepositoryImpl(database)
            val multiOptions =
                SessionOptions(listOf(Level.A2, Level.B1), itemCount = 2, mode = PracticeMode.HARD)
            val sessionId =
                repository.createSession(
                    ExerciseType.LUECKENTEXT,
                    multiOptions,
                    TutorLanguage.ENGLISH,
                    AppOpen(OpenKind.COLD, 10L),
                    now = 10L,
                ).id
            val items = listOf(ReplyItem("1", Level.B1), ReplyItem("2", Level.A2))
            val opening =
                reply(items = items, targetWords = listOf("der Tisch, -e", "gehen"))
                    .copy(pinned = "cloze", topic = "Berlin")
            repository.applyTutorTurn(
                sessionId,
                opening,
                TurnChanges(items, emptyList(), finished = false),
                now = 20L,
            )
            repository.storeUserMessage(sessionId, "1: b, 2: a", now = 25L)
            val grades =
                listOf(
                    ReplyGrade("1", false, null, "a", "b", "why", MistakeCategory.CASE_ENDINGS),
                    ReplyGrade("2", true, null, "a", "a", "ok", null),
                )
            val gradingReply =
                reply(words = listOf(ReplyWord("der Tisch, -e", WordClass.NOUN)))
                    .copy(pinned = "ignored", topic = "ignored", targetWords = listOf("ignored"))

            repository.applyTutorTurn(
                sessionId,
                gradingReply,
                TurnChanges(emptyList(), grades, true),
                now = 30L,
            )

            val snapshot = requireNotNull(repository.getSnapshot(sessionId))
            val session = requireNotNull(database.sessionDao().get(sessionId))
            assertEquals(multiOptions, snapshot.options)
            assertEquals("cloze", snapshot.pinnedText)
            assertEquals("Berlin", session.topic)
            assertEquals("der Tisch, -e\ngehen", session.targetWords)
            assertEquals("COLD", session.openKind)
            assertEquals(10L, session.openedAt)
            assertEquals(20L, session.firstQuestionAt)
            assertEquals(30L, session.finishedAt)
            assertEquals(25L, session.lastActionAt)
            assertEquals(2L, session.inputTokens)
            assertEquals(4L, session.outputTokens)
            assertTrue(snapshot.isFinished)
            assertEquals(listOf(Level.B1, Level.A2), snapshot.items.map { it.level })
            assertEquals(listOf(Level.B1, Level.A2), snapshot.grades.map { it.level })
            assertEquals(TutorTurnRole.USER, snapshot.messages[1].role)
            assertEquals(
                MistakeCategory.CASE_ENDINGS,
                snapshot.messages
                    .last()
                    .grades
                    .first()
                    .mistakeCategory,
            )
            assertEquals(1, database.wordCandidateDao().forSession(sessionId).size)
        }

    @Test
    fun recentPracticeData_filtersOrdersLimits_andApplyMissingSessionFails() =
        runTest {
            val repository = SessionRepositoryImpl(newDatabase())

            suspend fun session(
                word: String,
                openedAt: Long,
                secondWord: String? = null,
            ): Long {
                val id =
                    repository.createSession(
                        ExerciseType.LUECKENTEXT,
                        options,
                        TutorLanguage.ENGLISH,
                        AppOpen(OpenKind.COLD, openedAt),
                        now = openedAt,
                    ).id
                val turn =
                    reply(
                        items = listOf(ReplyItem("1", Level.A1)),
                        targetWords = listOfNotNull(word, secondWord),
                    ).copy(topic = word)
                repository.applyTutorTurn(
                    id,
                    turn,
                    TurnChanges(turn.items, emptyList(), false),
                    now =
                        openedAt + 1,
                )
                return id
            }
            session("oldest", 10L)
            session("der Tisch, -e", 20L, secondWord = "gehen")
            repository.createSession(
                ExerciseType.LUECKENTEXT,
                options,
                TutorLanguage.ENGLISH,
                AppOpen(OpenKind.COLD, 25L),
                now = 25L,
            )
            val current = session("current", 30L)

            val data = repository.recentPracticeData(ExerciseType.LUECKENTEXT, current, limit = 1)

            assertEquals(listOf("der Tisch, -e"), data.recentTopics)
            assertEquals(listOf("der Tisch, -e", "gehen"), data.recentTargetWords)
            assertTrue(
                repository
                    .applyTutorTurn(
                        999L,
                        reply(),
                        TurnChanges(emptyList(), emptyList(), false),
                        now = 1L,
                    ).isFailure,
            )
        }

    @Test
    fun eightItemOpening_persistsTopicTargetWordsAndEightItems() =
        runTest {
            val database = newDatabase()
            val repository = SessionRepositoryImpl(database)
            val eightOptions =
                SessionOptions(listOf(Level.A1), itemCount = 8, mode = PracticeMode.STANDARD)
            val sessionId =
                repository.createSession(
                    ExerciseType.LUECKENTEXT,
                    eightOptions,
                    TutorLanguage.ENGLISH,
                    AppOpen(OpenKind.COLD, 100L),
                    now = 100L,
                ).id
            val items = (1..8).map { ReplyItem(it.toString(), Level.A1) }
            val targetWords =
                listOf(
                    "aufstehen",
                    "trinken",
                    "Dusche",
                    "Arbeit",
                    "Bus",
                    "gehen",
                    "Buch",
                    "schlafen",
                )
            val opening =
                reply(items = items, targetWords = targetWords)
                    .copy(pinned = "Jeden Morgen (1) ich früh auf...", topic = "Mein Morgen")

            val saved =
                repository.applyTutorTurn(
                    sessionId,
                    opening,
                    TurnChanges(items, emptyList(), finished = false),
                    now = 105L,
                )

            assertTrue(saved.isSuccess)
            val session = requireNotNull(database.sessionDao().get(sessionId))
            val snapshot = requireNotNull(repository.getSnapshot(sessionId))
            assertEquals("Mein Morgen", session.topic)
            assertEquals(targetWords.joinToString("\n"), session.targetWords)
            assertEquals(8, snapshot.items.size)
        }
    @Test
    fun aNewSession_leavesTheActiveOne_andKeepsTheChoices() =
        runTest {
            val database = newDatabase()
            val repository = SessionRepositoryImpl(database)
            val chosen = options.copy(focus = "CASE_ENDINGS", topic = "Reisen", harder = true)

            val first = create(repository, options, now = 0L)
            val second = create(repository, chosen, now = 1L)

            assertEquals(false, first.leftAnother)
            assertEquals(true, second.leftAnother)
            assertEquals(SessionStatus.LEFT, repository.getSnapshot(first.id)?.status)
            assertEquals(chosen, repository.latestOptions(ExerciseType.LUECKENTEXT))

            repository.leaveSession(second.id, now = 2L)
            repository.addTokens(second.id, TokenUsage(3, 4))

            val row = requireNotNull(database.sessionDao().get(second.id))
            assertEquals("LEFT", row.status)
            assertEquals(1, row.leftCount)
            assertEquals(3L, row.inputTokens)
            assertEquals(4L, row.outputTokens)
        }

    @Test
    fun aFinishedSession_staysFinished_afterLeavingAndANewStart() =
        runTest {
            val database = newDatabase()
            val repository = SessionRepositoryImpl(database)
            val first = create(repository, options, now = 0L)
            val items = listOf(ReplyItem("1", Level.A1))
            repository.applyTutorTurn(
                first.id,
                reply(items = items, targetWords = emptyList()),
                TurnChanges(items, emptyList(), finished = true),
                now = 1L,
            )

            repository.leaveSession(first.id, now = 2L)
            val second = create(repository, options, now = 3L)

            val row = requireNotNull(database.sessionDao().get(first.id))
            assertEquals("FINISHED", row.status)
            assertEquals(0, row.leftCount)
            assertEquals(false, second.leftAnother)
        }

    @Test
    fun practiceData_coversOnlyTheNewestTenOtherSessions() =
        runTest {
            val repository = SessionRepositoryImpl(newDatabase())
            repeat(12) { index ->
                val id = create(repository, options, now = index.toLong()).id
                val opening =
                    reply(items = listOf(ReplyItem("1", Level.A1)), targetWords = listOf("w$index"))
                        .copy(topic = "topic $index")
                repository.applyTutorTurn(
                    id,
                    opening,
                    TurnChanges(opening.items, emptyList(), finished = false),
                    now = index.toLong(),
                )
            }

            val data = repository.recentPracticeData(ExerciseType.LUECKENTEXT, currentSessionId = 0L)

            assertEquals((11 downTo 2).map { "topic $it" }, data.recentTopics)
            assertEquals((11 downTo 2).map { "w$it" }, data.recentTargetWords)
        }

    @Test
    fun suggestions_areCached_andAnEmptyOrBlankListKeepsTheOldChips() =
        runTest {
            val repository = SuggestionRepositoryImpl(newDatabase())
            repository.save(ExerciseType.LUECKENTEXT, Suggestions(listOf("a", "b"), listOf("c")))

            repository.save(ExerciseType.LUECKENTEXT, Suggestions(listOf("d"), emptyList()))
            repository.save(ExerciseType.LUECKENTEXT, Suggestions(listOf("   "), listOf("\n")))

            assertEquals(
                Suggestions(listOf("d"), listOf("c")),
                repository.get(ExerciseType.LUECKENTEXT),
            )
        }

    private suspend fun create(
        repository: SessionRepositoryImpl,
        options: SessionOptions,
        now: Long,
    ) = repository.createSession(
        ExerciseType.LUECKENTEXT,
        options,
        TutorLanguage.ENGLISH,
        AppOpen(OpenKind.COLD, now),
        now,
    )

    @Test
    fun aColdSession_countsActiveTimeBetweenUserActions_cappedAtFiveMinutes() =
        runTest {
            val database = newDatabase()
            val repository = SessionRepositoryImpl(database)
            val id =
                repository
                    .createSession(
                        ExerciseType.LUECKENTEXT,
                        options,
                        TutorLanguage.ENGLISH,
                        AppOpen(OpenKind.COLD, 500L),
                        now = 1_000L,
                    ).id
            val opening = reply(items = listOf(ReplyItem("1", Level.A1)))
            repository.applyTutorTurn(
                id,
                opening,
                TurnChanges(opening.items, emptyList(), finished = false),
                now = 20_000L,
            )

            repository.storeUserMessage(id, "first", now = 61_000L)
            repository.storeUserMessage(id, "second", now = 541_000L)
            repository.leaveSession(id, now = 551_000L)

            val session = requireNotNull(database.sessionDao().get(id))
            assertEquals("COLD", session.openKind)
            assertEquals(500L, session.openedAt)
            assertEquals(60L + 300L + 10L, session.activeSeconds)
        }

    @Test
    fun aSessionNoAppOpenLedTo_hasNoOpenKind() =
        runTest {
            val database = newDatabase()

            val id =
                SessionRepositoryImpl(database)
                    .createSession(
                        ExerciseType.LUECKENTEXT,
                        options,
                        TutorLanguage.ENGLISH,
                        open = null,
                        now = 7L,
                    ).id

            val session = requireNotNull(database.sessionDao().get(id))
            assertEquals("", session.openKind)
            assertEquals(7L, session.openedAt)
        }

    @Test
    fun createSession_addsNoActiveSecondsToTheSessionItCloses() =
        runTest {
            val database = newDatabase()
            val repository = SessionRepositoryImpl(database)
            val firstId = create(repository, options, now = 1_000L).id

            val second = create(repository, options, now = 61_000L)

            assertTrue(second.leftAnother)
            val first = requireNotNull(database.sessionDao().get(firstId))
            assertEquals("LEFT", first.status)
            assertEquals(0L, first.activeSeconds)
        }
}

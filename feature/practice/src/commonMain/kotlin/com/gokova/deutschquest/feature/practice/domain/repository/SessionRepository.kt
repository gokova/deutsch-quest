package com.gokova.deutschquest.feature.practice.domain.repository

import com.gokova.deutschquest.core.ai.domain.PracticeData
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TokenUsage
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.feature.practice.domain.model.AppOpen
import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.feature.practice.domain.model.CreatedSession
import com.gokova.deutschquest.feature.practice.domain.model.SessionSnapshot
import com.gokova.deutschquest.feature.practice.domain.model.TurnChanges

interface SessionRepository {
    /**
     * Opens a new ACTIVE session row with the given fixed options (AD-14: records
     * openKind/openedAt). Any session still ACTIVE becomes LEFT in the same transaction (INV-16).
     */
    suspend fun createSession(
        exerciseType: ExerciseType,
        options: SessionOptions,
        tutorLanguage: TutorLanguage,
        open: AppOpen?,
        now: Long,
    ): CreatedSession

    /** Marks the session LEFT if it is still ACTIVE (E01-REQ-38). */
    suspend fun leaveSession(
        sessionId: Long,
        now: Long,
    )

    /** Adds the time since the last user action to the active seconds (AD-14). */
    suspend fun recordUserAction(
        sessionId: Long,
        now: Long,
    )

    /** The options of the exercise's newest session, or null before the first one. */
    suspend fun latestOptions(exerciseType: ExerciseType): SessionOptions?

    /** Adds the tokens of a call that committed no turn, such as a suggestion request. */
    suspend fun addTokens(
        sessionId: Long,
        usage: TokenUsage,
    )

    suspend fun getSnapshot(sessionId: Long): SessionSnapshot?

    /** AD-18: stores the user's answer immediately, before the provider is ever called. */
    suspend fun storeUserMessage(
        sessionId: Long,
        text: String,
        now: Long,
    )

    /**
     * One transaction (AD-3): the tutor message, new items, new grades, word candidates and
     * the Session row's totals/status/times. Nothing here is visible until it all commits
     * (INV-9); a failure here changes nothing already committed.
     */
    suspend fun applyTutorTurn(
        sessionId: Long,
        reply: TutorReply,
        changes: TurnChanges,
        now: Long,
    ): Result<Unit>

    /** INV-18: topics and target words of the exercise's last [limit] other sessions. */
    suspend fun recentPracticeData(
        exerciseType: ExerciseType,
        currentSessionId: Long,
        limit: Int = 10,
    ): PracticeData
}

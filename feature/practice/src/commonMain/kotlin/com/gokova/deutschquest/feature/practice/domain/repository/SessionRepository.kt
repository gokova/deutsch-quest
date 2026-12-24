package com.gokova.deutschquest.feature.practice.domain.repository

import com.gokova.deutschquest.core.ai.domain.PracticeData
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.feature.practice.domain.model.SessionSnapshot
import com.gokova.deutschquest.feature.practice.domain.model.TurnChanges

interface SessionRepository {
    /**
     * Opens a new ACTIVE session row with the given fixed options (AD-14: records
     * openKind/openedAt).
     */
    suspend fun createSession(
        exerciseType: ExerciseType,
        options: SessionOptions,
        tutorLanguage: TutorLanguage,
        openKind: String,
        now: Long,
    ): Long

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

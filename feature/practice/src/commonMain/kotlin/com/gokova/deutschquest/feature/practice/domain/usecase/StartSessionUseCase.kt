package com.gokova.deutschquest.feature.practice.domain.usecase

import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.feature.practice.domain.AppOpenTracker
import com.gokova.deutschquest.feature.practice.domain.PracticeClock
import com.gokova.deutschquest.feature.practice.domain.TutorLanguageSource
import com.gokova.deutschquest.feature.practice.domain.model.CreatedSession
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository

/** Opens a new session row (ACTIVE, no messages yet); the opening call is a separate turn. */
class StartSessionUseCase(
    private val sessionRepository: SessionRepository,
    private val tutorLanguageSource: TutorLanguageSource,
    private val clock: PracticeClock,
    private val appOpenTracker: AppOpenTracker,
    private val leaveSession: LeaveSessionUseCase,
) {
    suspend operator fun invoke(
        exerciseType: ExerciseType,
        options: SessionOptions,
    ): CreatedSession {
        leaveSession.awaitPending()
        val open = appOpenTracker.pending
        val created =
            sessionRepository.createSession(
                exerciseType = exerciseType,
                options = options,
                tutorLanguage = tutorLanguageSource.current(),
                open = open,
                now = clock.nowMillis(),
            )
        appOpenTracker.enter(created.id)
        return created
    }

    /** A stored session is back on screen, so no new one may claim the pending open. */
    fun resume(sessionId: Long) = appOpenTracker.enter(sessionId)
}

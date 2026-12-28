package com.gokova.deutschquest.feature.practice.domain.usecase

import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.feature.practice.domain.PracticeClock
import com.gokova.deutschquest.feature.practice.domain.TutorLanguageSource
import com.gokova.deutschquest.feature.practice.domain.model.CreatedSession
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository

/** Opens a new session row (ACTIVE, no messages yet); the opening call is a separate turn. */
class StartSessionUseCase(
    private val sessionRepository: SessionRepository,
    private val tutorLanguageSource: TutorLanguageSource,
    private val clock: PracticeClock,
) {
    suspend operator fun invoke(
        exerciseType: ExerciseType,
        options: SessionOptions,
        openKind: String,
    ): CreatedSession =
        sessionRepository.createSession(
            exerciseType = exerciseType,
            options = options,
            tutorLanguage = tutorLanguageSource.current(),
            openKind = openKind,
            now = clock.nowMillis(),
        )
}

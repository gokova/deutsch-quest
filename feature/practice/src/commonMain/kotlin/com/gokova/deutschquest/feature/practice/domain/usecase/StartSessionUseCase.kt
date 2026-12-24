package com.gokova.deutschquest.feature.practice.domain.usecase

import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.feature.practice.domain.PracticeClock
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository

/** Opens a new session row (ACTIVE, no messages yet); the opening call is a separate turn. */
class StartSessionUseCase(
    private val sessionRepository: SessionRepository,
    private val clock: PracticeClock,
) {
    suspend operator fun invoke(
        exerciseType: ExerciseType,
        options: SessionOptions,
        tutorLanguage: TutorLanguage,
        openKind: String,
    ): Long =
        sessionRepository.createSession(
            exerciseType = exerciseType,
            options = options,
            tutorLanguage = tutorLanguage,
            openKind = openKind,
            now = clock.nowMillis(),
        )
}

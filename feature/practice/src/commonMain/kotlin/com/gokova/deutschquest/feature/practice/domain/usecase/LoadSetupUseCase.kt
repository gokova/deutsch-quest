package com.gokova.deutschquest.feature.practice.domain.usecase

import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.feature.practice.domain.model.DEFAULT_SESSION_OPTIONS
import com.gokova.deutschquest.feature.practice.domain.model.SetupData
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository
import com.gokova.deutschquest.feature.practice.domain.repository.SuggestionRepository

/** What the setup sheet opens with: the last choices (never Harder) and the cached chips. */
class LoadSetupUseCase(
    private val sessionRepository: SessionRepository,
    private val suggestionRepository: SuggestionRepository,
) {
    suspend operator fun invoke(exerciseType: ExerciseType): SetupData {
        val last = sessionRepository.latestOptions(exerciseType) ?: DEFAULT_SESSION_OPTIONS
        val cached = suggestionRepository.get(exerciseType)
        return SetupData(
            options = last.copy(harder = false),
            topics = cached?.topics.orEmpty(),
            focuses = cached?.focuses.orEmpty(),
        )
    }
}

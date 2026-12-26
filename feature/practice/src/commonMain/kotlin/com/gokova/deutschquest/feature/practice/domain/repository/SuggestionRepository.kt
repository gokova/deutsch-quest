package com.gokova.deutschquest.feature.practice.domain.repository

import com.gokova.deutschquest.core.ai.domain.Suggestions
import com.gokova.deutschquest.core.model.ExerciseType

/** The cached setup-sheet chips of each exercise. */
interface SuggestionRepository {
    suspend fun get(exerciseType: ExerciseType): Suggestions?

    /** An empty list keeps the chips already cached for that row. */
    suspend fun save(
        exerciseType: ExerciseType,
        suggestions: Suggestions,
    )
}

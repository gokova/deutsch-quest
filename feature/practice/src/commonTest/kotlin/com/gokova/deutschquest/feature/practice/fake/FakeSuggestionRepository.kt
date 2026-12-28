package com.gokova.deutschquest.feature.practice.fake

import com.gokova.deutschquest.core.ai.domain.Suggestions
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.feature.practice.domain.repository.SuggestionRepository

class FakeSuggestionRepository(
    var stored: Suggestions? = null,
    var failSave: Boolean = false,
) : SuggestionRepository {
    override suspend fun get(exerciseType: ExerciseType): Suggestions? = stored

    override suspend fun save(
        exerciseType: ExerciseType,
        suggestions: Suggestions,
    ) {
        if (failSave) error("save failed")
        // As the contract says: an empty list keeps the cached chips.
        stored =
            Suggestions(
                topics = suggestions.topics.ifEmpty { stored?.topics.orEmpty() },
                focuses = suggestions.focuses.ifEmpty { stored?.focuses.orEmpty() },
            )
    }
}

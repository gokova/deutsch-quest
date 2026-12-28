package com.gokova.deutschquest.feature.practice.data

import com.gokova.deutschquest.core.ai.domain.Suggestions
import com.gokova.deutschquest.core.database.AppDatabase
import com.gokova.deutschquest.core.database.entity.SuggestionCacheEntity
import androidx.room3.withWriteTransaction
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.feature.practice.domain.repository.SuggestionRepository

class SuggestionRepositoryImpl(
    private val appDatabase: AppDatabase,
) : SuggestionRepository {
    private val dao = appDatabase.suggestionCacheDao()

    override suspend fun get(exerciseType: ExerciseType): Suggestions? =
        dao.get(exerciseType.code)?.let { Suggestions(it.topics.toList(), it.focuses.toList()) }

    override suspend fun save(
        exerciseType: ExerciseType,
        suggestions: Suggestions,
    ) {
        // One transaction, so two refreshes cannot mix an old row into a newer one.
        appDatabase.withWriteTransaction {
            val old = dao.get(exerciseType.code)
            dao.upsert(
                SuggestionCacheEntity(
                    exerciseType = exerciseType.code,
                    topics = suggestions.topics.toColumn(old?.topics),
                    focuses = suggestions.focuses.toColumn(old?.focuses),
                ),
            )
        }
    }

    private fun List<String>.toColumn(previous: String?): String {
        val cleaned = map { it.trim() }.filter { it.isNotEmpty() }
        return if (cleaned.isEmpty()) {
            previous.orEmpty()
        } else {
            cleaned.joinToString(WORD_SEPARATOR)
        }
    }

    private fun String.toList(): List<String> = split(WORD_SEPARATOR).filter { it.isNotBlank() }
}

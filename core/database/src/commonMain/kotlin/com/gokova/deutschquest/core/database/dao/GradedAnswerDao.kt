package com.gokova.deutschquest.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.gokova.deutschquest.core.database.entity.GradedAnswerEntity

@Dao
interface GradedAnswerDao {
    @Insert
    suspend fun insertAll(answers: List<GradedAnswerEntity>)

    @Query(
        "SELECT g.* FROM graded_answer g " +
            "LEFT JOIN exercise_item e ON e.sessionId = g.sessionId AND e.itemId = g.itemId " +
            "WHERE g.sessionId = :sessionId ORDER BY e.position IS NULL, e.position, g.itemId",
    )
    suspend fun forSession(sessionId: Long): List<GradedAnswerEntity>
}

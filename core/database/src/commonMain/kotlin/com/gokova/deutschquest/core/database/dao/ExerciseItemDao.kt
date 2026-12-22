package com.gokova.deutschquest.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.gokova.deutschquest.core.database.entity.ExerciseItemEntity

@Dao
interface ExerciseItemDao {
    @Insert
    suspend fun insertAll(items: List<ExerciseItemEntity>)

    @Query("SELECT * FROM exercise_item WHERE sessionId = :sessionId ORDER BY position")
    suspend fun forSession(sessionId: Long): List<ExerciseItemEntity>
}

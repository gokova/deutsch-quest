package com.gokova.deutschquest.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.gokova.deutschquest.core.database.entity.WordCandidateEntity

@Dao
interface WordCandidateDao {
    @Insert
    suspend fun insertAll(candidates: List<WordCandidateEntity>)

    @Query("SELECT * FROM word_candidate WHERE sessionId = :sessionId ORDER BY id")
    suspend fun forSession(sessionId: Long): List<WordCandidateEntity>
}

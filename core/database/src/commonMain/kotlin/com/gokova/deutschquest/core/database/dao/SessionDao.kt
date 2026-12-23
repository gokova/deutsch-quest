package com.gokova.deutschquest.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.gokova.deutschquest.core.database.entity.SessionEntity

@Dao
interface SessionDao {
    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Query("SELECT * FROM session WHERE id = :id")
    suspend fun get(id: Long): SessionEntity?

    /**
     * Writes back status, the OKR totals and the per-turn times after a graded turn (AD-3, AD-14).
     */
    @Update
    suspend fun update(session: SessionEntity)

    /**
     * INV-18: the exercise's most recent sessions, newest first, to avoid repeating their topics.
     */
    @Query(
        "SELECT * FROM session WHERE exerciseType = :exerciseType AND id != :excludedId " +
            "AND TRIM(topic) != '' ORDER BY openedAt DESC, id DESC LIMIT :limit",
    )
    suspend fun recent(
        exerciseType: String,
        excludedId: Long,
        limit: Int,
    ): List<SessionEntity>
}

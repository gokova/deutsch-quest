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

    @Query(
        "SELECT * FROM session WHERE exerciseType = :exerciseType " +
            "ORDER BY openedAt DESC, id DESC LIMIT 1",
    )
    suspend fun latest(exerciseType: String): SessionEntity?

    /** INV-16: every still ACTIVE session becomes LEFT; returns how many did. */
    @Query(
        "UPDATE session SET status = 'LEFT', leftCount = leftCount + 1, lastActionAt = :now " +
            "WHERE status = 'ACTIVE'",
    )
    suspend fun leaveAllActive(now: Long): Int

    /** Leaving is a user action too, so it counts towards the active seconds. */
    @Query(
        "UPDATE session SET status = 'LEFT', leftCount = leftCount + 1, " +
            "activeSeconds = activeSeconds + " +
            "(MIN(MAX(:now - lastActionAt, 0), 300000) + 500) / 1000, " +
            "lastActionAt = :now WHERE id = :id AND status = 'ACTIVE'",
    )
    suspend fun leave(
        id: Long,
        now: Long,
    )

    /** AD-14: a gap between user actions counts for at most 5 minutes. */
    @Query(
        "UPDATE session SET " +
            "activeSeconds = activeSeconds + " +
            "(MIN(MAX(:now - lastActionAt, 0), 300000) + 500) / 1000, " +
            "lastActionAt = :now WHERE id = :id",
    )
    suspend fun recordUserAction(
        id: Long,
        now: Long,
    )

    @Query(
        "UPDATE session SET inputTokens = inputTokens + :input, " +
            "outputTokens = outputTokens + :output WHERE id = :id",
    )
    suspend fun addTokens(
        id: Long,
        input: Long,
        output: Long,
    )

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

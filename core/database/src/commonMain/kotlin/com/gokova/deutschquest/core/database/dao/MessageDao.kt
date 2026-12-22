package com.gokova.deutschquest.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.gokova.deutschquest.core.database.entity.MessageEntity

@Dao
interface MessageDao {
    @Insert
    suspend fun insert(message: MessageEntity): Long

    @Query("SELECT * FROM message WHERE sessionId = :sessionId ORDER BY createdAt, id")
    suspend fun forSession(sessionId: Long): List<MessageEntity>
}

package com.gokova.deutschquest.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.gokova.deutschquest.core.database.entity.SuggestionCacheEntity

@Dao
interface SuggestionCacheDao {
    @Query("SELECT * FROM suggestion_cache WHERE exerciseType = :exerciseType")
    suspend fun get(exerciseType: String): SuggestionCacheEntity?

    @Upsert
    suspend fun upsert(cache: SuggestionCacheEntity)
}

package com.gokova.deutschquest.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/** The last suggested chips of one exercise; each list is stored one value per line. */
@Entity(tableName = "suggestion_cache")
data class SuggestionCacheEntity(
    @PrimaryKey val exerciseType: String,
    val topics: String,
    val focuses: String,
)

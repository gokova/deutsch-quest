package com.gokova.deutschquest.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey

/** An item the tutor set for a session. The level stays hidden during the exercise (AD-6). */
@Entity(
    tableName = "exercise_item",
    primaryKeys = ["sessionId", "itemId"],
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class ExerciseItemEntity(
    val sessionId: Long,
    val itemId: String,
    val level: String,
    val position: Int,
)

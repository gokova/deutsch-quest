package com.gokova.deutschquest.core.database.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey

/**
 * The one grade of an item (AD-22). [messageId] has no foreign key on purpose: grades must
 * survive when expiry deletes the message that carried them.
 */
@Entity(
    tableName = "graded_answer",
    primaryKeys = ["sessionId", "itemId"],
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ExerciseItemEntity::class,
            parentColumns = ["sessionId", "itemId"],
            childColumns = ["sessionId", "itemId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class GradedAnswerEntity(
    val sessionId: Long,
    val itemId: String,
    val messageId: Long,
    val correct: Boolean,
    val score: Int?,
    val correctAnswer: String,
    val userAnswer: String,
    val reason: String,
    val mistakeCategory: String?,
)

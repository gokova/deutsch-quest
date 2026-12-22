package com.gokova.deutschquest.core.database.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * One practice session. Enums are stored as stable string codes and times as UTC epoch
 * milliseconds. The OKR columns follow AD-14 so metrics survive message expiry.
 */
@Entity(tableName = "session")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseType: String,
    val status: String,
    val levels: String,
    val itemCount: Int,
    val mode: String,
    val focus: String?,
    val topicChoice: String?,
    val harder: Boolean,
    val tutorLanguage: String,
    val topic: String,
    val targetWords: String,
    val pinnedText: String,
    val openKind: String,
    val openedAt: Long,
    val startedAt: Long,
    val firstQuestionAt: Long?,
    val finishedAt: Long?,
    val leftCount: Int,
    val resumedCount: Int,
    val inputTokens: Long,
    val outputTokens: Long,
    val activeSeconds: Long,
    val lastActionAt: Long,
)

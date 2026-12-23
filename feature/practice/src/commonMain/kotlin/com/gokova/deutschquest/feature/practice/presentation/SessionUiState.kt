package com.gokova.deutschquest.feature.practice.presentation

import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory

/**
 * One screen state per AD-27's generic failure handling; never a place to store a one-time event.
 */
sealed interface SessionUiState {
    data object Opening : SessionUiState

    data object OpenFailed : SessionUiState

    data class Content(
        val pinnedText: String,
        val messages: List<ChatMessageUi>,
        val isSending: Boolean,
        val isFinished: Boolean,
        val summary: SessionSummaryUi?,
    ) : SessionUiState
}

/** [grades] is non-empty on a tutor turn that graded items; it renders as the grading card. */
data class ChatMessageUi(
    val fromUser: Boolean,
    val text: String,
    val grades: List<GradeRowUi> = emptyList(),
)

data class GradeRowUi(
    val itemId: String,
    val correct: Boolean,
    val correctAnswer: String,
    val userAnswer: String,
    val reason: String,
    val category: MistakeCategory?,
)

/** [perLevel] is empty for a single-level session, which shows only the total score. */
data class SessionSummaryUi(
    val correctCount: Int,
    val totalCount: Int,
    val perLevel: List<LevelScoreUi>,
    val mistakeCounts: List<MistakeCountUi>,
)

data class LevelScoreUi(
    val level: Level,
    val correct: Int,
    val total: Int,
)

data class MistakeCountUi(
    val category: MistakeCategory,
    val count: Int,
)

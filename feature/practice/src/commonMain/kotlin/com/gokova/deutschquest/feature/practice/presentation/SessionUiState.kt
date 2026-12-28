package com.gokova.deutschquest.feature.practice.presentation

import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory

/**
 * One state per screen; never a place to store a one-time event.
 */
sealed interface SessionUiState {
    data object Opening : SessionUiState

    /** A null [failure] means the session could not be saved or read. */
    data class OpenFailed(val failure: SessionFailure? = null) : SessionUiState

    data class Content(
        val pinnedText: String,
        val messages: List<ChatMessageUi>,
        val isSending: Boolean,
        val isFinished: Boolean,
        val summary: SessionSummaryUi?,
        /** Shown under the last answer; most kinds keep Send disabled while set. */
        val failure: SessionFailure? = null,
        /** An answer that could not be stored goes back into the composer. */
        val unsentAnswer: String? = null,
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

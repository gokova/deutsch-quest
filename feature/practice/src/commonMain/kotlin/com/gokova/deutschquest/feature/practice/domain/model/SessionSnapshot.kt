package com.gokova.deutschquest.feature.practice.domain.model

import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.core.model.TutorLanguage

enum class SessionStatus { ACTIVE, LEFT, FINISHED }

data class SessionMessage(
    val role: TutorTurnRole,
    val text: String,
    val grades: List<GradedItemRecord> = emptyList(),
)

data class GradedItemRecord(
    val itemId: String,
    val level: Level,
    val correct: Boolean,
    val correctAnswer: String,
    val userAnswer: String,
    val reason: String,
    val mistakeCategory: MistakeCategory?,
)

/** Everything a running session needs: its options, ledger, messages and totals. */
data class SessionSnapshot(
    val id: Long,
    val exerciseType: ExerciseType,
    val status: SessionStatus,
    val options: SessionOptions,
    val tutorLanguage: TutorLanguage,
    val pinnedText: String,
    val messages: List<SessionMessage>,
    val items: List<LedgerItem>,
    val grades: List<GradedItemRecord>,
) {
    val isFinished: Boolean get() = status == SessionStatus.FINISHED
}

/**
 * Fixed first-time options for 1b's tile tap (A1, 8 blanks, Standard); story 3 adds a setup sheet.
 */
val DEFAULT_SESSION_OPTIONS =
    SessionOptions(levels = listOf(Level.A1), itemCount = 8, mode = PracticeMode.STANDARD)

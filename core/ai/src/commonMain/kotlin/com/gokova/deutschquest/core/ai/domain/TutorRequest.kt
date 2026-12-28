package com.gokova.deutschquest.core.ai.domain

import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.TutorLanguage

/** One turn of the session history sent back to the tutor on every call (AD-8). */
data class TutorTurn(
    val role: TutorTurnRole,
    val text: String,
)

enum class TutorTurnRole { USER, TUTOR }

/** Difficulty of the item-setting reply's word bank (Lückentext). */
enum class PracticeMode { STANDARD, HARD, MIXED }

/**
 * The session's fixed options, chosen in the setup sheet. A null [focus] or [topic] means "tutor
 * picks". [harder] raises the difficulty inside the same [levels].
 */
data class SessionOptions(
    val levels: List<Level>,
    val itemCount: Int,
    val mode: PracticeMode,
    val focus: String? = null,
    val topic: String? = null,
    val harder: Boolean = false,
) {
    init {
        require(levels.isNotEmpty()) { "levels must not be empty" }
        require(itemCount > 0) { "itemCount must be positive" }
    }
}

/**
 * The user's own practice data the frame may send (INV-8, INV-18): topics and target words of
 * the exercise's last sessions, to avoid repeats.
 */
data class PracticeData(
    val recentTopics: List<String> = emptyList(),
    val recentTargetWords: List<String> = emptyList(),
)

/** Everything one tutor call needs. `:core:ai` builds the five-layer frame from this (AD-7). */
data class TutorRequest(
    val exerciseType: ExerciseType,
    val options: SessionOptions,
    val practiceData: PracticeData,
    val tutorLanguage: TutorLanguage,
    val history: List<TutorTurn>,
)

package com.gokova.deutschquest.feature.practice.domain.model

/**
 * What the ViewModel sees after a turn (AD-21): never a raw
 * [TutorError][com.gokova.deutschquest.core.ai.domain.TutorError].
 */
sealed interface TurnOutcome {
    data object Applied : TurnOutcome

    data class Failed(val kind: TurnFailure) : TurnOutcome
}

/** Why a turn committed nothing; the screen has a message for each. */
enum class TurnFailure {
    NETWORK,
    UNAVAILABLE,
    RATE_LIMITED,
    INVALID_KEY,
    MODEL_RETIRED,
    MALFORMED,
    BLOCKED,
    SAVE_FAILED,
}

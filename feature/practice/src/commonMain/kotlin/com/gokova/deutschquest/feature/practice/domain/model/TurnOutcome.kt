package com.gokova.deutschquest.feature.practice.domain.model

/**
 * What the ViewModel sees after a turn (AD-21): never a raw
 * [TutorError][com.gokova.deutschquest.core.ai.domain.TutorError].
 */
sealed interface TurnOutcome {
    data object Applied : TurnOutcome

    data class Failed(val kind: TurnFailure) : TurnOutcome
}

/** Story 1 maps every one of these to the same generic failure state (AD-27). */
enum class TurnFailure { NETWORK, RATE_LIMITED, INVALID_KEY, MODEL_RETIRED, MALFORMED, SAVE_FAILED }

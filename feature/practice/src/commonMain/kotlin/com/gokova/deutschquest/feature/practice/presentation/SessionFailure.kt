package com.gokova.deutschquest.feature.practice.presentation

import com.gokova.deutschquest.feature.practice.domain.model.TurnFailure

/** What the learner is told when the tutor's reply is missing (EXPERIENCE.md state patterns). */
enum class SessionFailure {
    UNREACHABLE,

    /** Gemini answered with a server error, or not in time. */
    BUSY,

    /** An unusable reply: it may repeat, so a different answer can be sent. */
    REJECTED,

    /** A safety block; like [REJECTED], a different answer can be sent. */
    BLOCKED,
    RATE_LIMITED,
    KEY_REJECTED,
    MODEL_RETIRED,

    /** A stored answer that never got a reply (AD-18). */
    NO_REPLY,
}

/** A failed save has its own snackbar; what stays on screen is an answer without a reply. */
internal fun TurnFailure.toSessionFailure(): SessionFailure =
    when (this) {
        TurnFailure.NETWORK -> SessionFailure.UNREACHABLE
        TurnFailure.UNAVAILABLE -> SessionFailure.BUSY
        TurnFailure.MALFORMED -> SessionFailure.REJECTED
        TurnFailure.BLOCKED -> SessionFailure.BLOCKED
        TurnFailure.RATE_LIMITED -> SessionFailure.RATE_LIMITED
        TurnFailure.INVALID_KEY -> SessionFailure.KEY_REJECTED
        TurnFailure.MODEL_RETIRED -> SessionFailure.MODEL_RETIRED
        TurnFailure.SAVE_FAILED -> SessionFailure.NO_REPLY
    }

/** Send stays disabled until Retry succeeds, unless the same answer may never succeed. */
internal val SessionFailure.blocksSend: Boolean
    get() = this != SessionFailure.REJECTED && this != SessionFailure.BLOCKED

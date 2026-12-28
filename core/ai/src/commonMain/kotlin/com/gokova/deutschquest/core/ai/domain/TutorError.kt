package com.gokova.deutschquest.core.ai.domain

/**
 * Every way a tutor call can fail (AD-4, AD-19). [TutorProvider.reply] carries one of these as
 * the failure of its [Result] via [TutorException].
 */
sealed interface TutorError {
    /** Gemini could not be reached; `:core:ai` already retried internally. */
    data object Network : TutorError

    /** Gemini was reached but failed or took too long; retried like [Network]. */
    data object Unavailable : TutorError

    /** The provider throttled the call. */
    data object RateLimited : TutorError

    /** The stored key was rejected. */
    data object InvalidKey : TutorError

    /** Gemini reports that the pinned model id no longer exists (AD-19). */
    data object ModelRetired : TutorError

    /** The reply did not parse against the Tutor reply schema. */
    data object Malformed : TutorError

    /** The provider refused the call on safety grounds. */
    data object Blocked : TutorError
}

/**
 * Wraps a [TutorError] so it can travel as the failure of a [Result]. [usage] is set when the
 * failed reply was still billed (AD-14).
 */
class TutorException(
    val error: TutorError,
    val usage: TokenUsage? = null,
) : Exception("Tutor call failed: $error")

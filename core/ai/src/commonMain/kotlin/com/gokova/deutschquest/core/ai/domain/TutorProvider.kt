package com.gokova.deutschquest.core.ai.domain

/**
 * The provider seam (AD-4). Domain types only; Gemini is the only v1 implementation.
 * [reply]'s failure is always a [TutorException] wrapping a [TutorError].
 */
interface TutorProvider {
    suspend fun reply(request: TutorRequest): Result<TutorReply>
}

package com.gokova.deutschquest.navigation.fake

import com.gokova.deutschquest.core.ai.domain.SuggestionRequest
import com.gokova.deutschquest.core.ai.domain.Suggestions
import com.gokova.deutschquest.core.ai.domain.TutorError
import com.gokova.deutschquest.core.ai.domain.TutorException
import com.gokova.deutschquest.core.ai.domain.TutorProvider
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.ai.domain.TutorRequest

/** Returns queued responses or falls back to [TutorError.Network]. */
class FakeTutorProvider(
    private val queued: MutableList<Result<TutorReply>> = mutableListOf(),
    private val onReply: suspend () -> Unit = {},
) : TutorProvider {
    override suspend fun suggest(request: SuggestionRequest): Result<Suggestions> =
        Result.failure(TutorException(TutorError.Network))

    override suspend fun reply(request: TutorRequest): Result<TutorReply> {
        onReply()
        return if (queued.isNotEmpty()) {
            queued.removeAt(0)
        } else {
            Result.failure(TutorException(TutorError.Network))
        }
    }
}

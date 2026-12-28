package com.gokova.deutschquest.feature.practice.fake

import com.gokova.deutschquest.core.ai.domain.SuggestionRequest
import com.gokova.deutschquest.core.ai.domain.Suggestions
import com.gokova.deutschquest.core.ai.domain.TutorProvider
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.ai.domain.TutorRequest
import kotlinx.coroutines.CompletableDeferred

/** Returns one queued [Result] per call, in order. Records every [TutorRequest] it was sent. */
class FakeTutorProvider(private val queued: MutableList<Result<TutorReply>>) : TutorProvider {
    val requests = mutableListOf<TutorRequest>()

    /** When set, a call stays pending until this completes. */
    var gate: CompletableDeferred<Unit>? = null

    /** Runs while a call is in progress, to look at what had happened before it. */
    var onReply: () -> Unit = {}

    var suggestions: Result<Suggestions> = Result.success(Suggestions(emptyList(), emptyList()))
    val queuedSuggestions = mutableListOf<Pair<CompletableDeferred<Unit>?, Result<Suggestions>>>()
    val suggestionRequests = mutableListOf<SuggestionRequest>()

    override suspend fun suggest(request: SuggestionRequest): Result<Suggestions> {
        suggestionRequests.add(request)
        if (queuedSuggestions.isNotEmpty()) {
            val (wait, result) = queuedSuggestions.removeAt(0)
            wait?.await()
            return result
        }
        return suggestions
    }

    override suspend fun reply(request: TutorRequest): Result<TutorReply> {
        requests.add(request)
        onReply()
        gate?.await()
        return queued.removeAt(0)
    }
}

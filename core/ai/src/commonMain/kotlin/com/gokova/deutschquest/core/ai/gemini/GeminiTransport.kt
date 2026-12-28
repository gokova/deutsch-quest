package com.gokova.deutschquest.core.ai.gemini

import com.gokova.deutschquest.core.ai.domain.TokenUsage
import com.gokova.deutschquest.core.ai.domain.TutorError
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json

/** The HTTP side of the Gemini calls (AD-4): key in a header only, transient retries. */
internal class GeminiTransport(
    private val json: Json,
    engine: HttpClientEngine,
    private val modelId: String,
    private val attemptListener: TutorAttemptListener,
) {
    // No logging plugin is installed: nothing about the request or response is ever logged
    // (AD-10, INV-7, E01-REQ-14).
    private val client =
        HttpClient(engine) {
            install(ContentNegotiation) { json(json) }
            // Structured-output calls can take well over OkHttp's 10 s default read timeout.
            install(HttpTimeout) {
                requestTimeoutMillis = GeminiConfig.REQUEST_TIMEOUT_MILLIS
                socketTimeoutMillis = GeminiConfig.REQUEST_TIMEOUT_MILLIS
            }
        }

    /** Posts [body] with the transient retries; [parse] reads the reply's JSON text. */
    suspend fun <T : Any> send(
        key: String,
        body: GeminiRequest,
        parse: (String, GeminiResponse) -> T?,
    ): AttemptOutcome<T> {
        var outcome: AttemptOutcome<T> =
            AttemptOutcome.Failure(TutorError.Network, retryable = false)
        for (attemptIndex in 0 until MAX_ATTEMPTS) {
            outcome = attemptOnce(key, body, attemptIndex + 1, parse)
            val failure = outcome as? AttemptOutcome.Failure
            val isLastAttempt = attemptIndex == MAX_ATTEMPTS - 1
            if (outcome is AttemptOutcome.Success || failure?.retryable != true || isLastAttempt) {
                break
            }
            delay((BACKOFF_MILLIS * (attemptIndex + 1)).milliseconds)
        }
        return outcome
    }

    private suspend fun <T : Any> attemptOnce(
        key: String,
        body: GeminiRequest,
        attempt: Int,
        parse: (String, GeminiResponse) -> T?,
    ): AttemptOutcome<T> {
        val response =
            try {
                client.post(GeminiConfig.generateContentUrl(modelId)) {
                    header(GeminiConfig.API_KEY_HEADER, key)
                    contentType(ContentType.Application.Json)
                    setBody(body)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (expectedFailure: Exception) {
                val trace = TutorAttemptTrace(attempt, null, expectedFailure.toString())
                attemptListener.onAttempt(trace)
                return AttemptOutcome.Failure(expectedFailure.toTutorError(), retryable = true)
            }
        return handleResponse(response, attempt, parse)
    }

    private suspend fun <T : Any> handleResponse(
        response: HttpResponse,
        attempt: Int,
        parse: (String, GeminiResponse) -> T?,
    ): AttemptOutcome<T> {
        val status = response.status.value
        val body = readBodyOrTrace(response, attempt)
        if (body == null && response.status.isSuccess()) {
            return AttemptOutcome.Failure(TutorError.Network, retryable = true)
        }
        // An error status still says what went wrong when its body cannot be read.
        val rawBody = body.orEmpty()
        return if (!response.status.isSuccess()) {
            val retryable =
                status == HTTP_TOO_MANY_REQUESTS ||
                    status == HTTP_REQUEST_TIMEOUT ||
                    status >= HTTP_SERVER_ERROR
            AttemptOutcome.Failure(mapHttpError(status, rawBody, attempt), retryable)
        } else {
            decodeSuccessBody(rawBody, status, attempt, parse)
        }
    }

    private suspend fun readBodyOrTrace(
        response: HttpResponse,
        attempt: Int,
    ): String? =
        try {
            response.bodyAsText()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (expectedFailure: Exception) {
            val detail = expectedFailure.toString()
            attemptListener.onAttempt(TutorAttemptTrace(attempt, response.status.value, detail))
            null
        }

    private fun <T : Any> decodeSuccessBody(
        rawBody: String,
        status: Int,
        attempt: Int,
        parse: (String, GeminiResponse) -> T?,
    ): AttemptOutcome<T> =
        try {
            val parsed = json.decodeFromString(GeminiResponse.serializer(), rawBody)
            attemptListener.onAttempt(TutorAttemptTrace(attempt, status, parsed.replyText()))
            readCandidate(parsed, parse)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            attemptListener.onAttempt(TutorAttemptTrace(attempt, status, rawBody))
            AttemptOutcome.Failure(TutorError.Malformed, retryable = false)
        }

    private fun <T : Any> readCandidate(
        response: GeminiResponse,
        parse: (String, GeminiResponse) -> T?,
    ): AttemptOutcome<T> {
        val finishReason = response.candidates.firstOrNull()?.finishReason
        if (response.promptFeedback?.blockReason != null ||
            finishReason in BLOCKED_FINISH_REASONS
        ) {
            return AttemptOutcome.Failure(TutorError.Blocked, false, response.tokenUsage())
        }
        val reply = response.replyText()?.let { parse(it, response) }
        return if (reply == null) {
            AttemptOutcome.Failure(TutorError.Malformed, false, response.tokenUsage())
        } else {
            AttemptOutcome.Success(reply)
        }
    }

    private fun mapHttpError(
        status: Int,
        rawBody: String,
        attempt: Int,
    ): TutorError {
        val errorBody =
            try {
                json.decodeFromString(GeminiErrorEnvelope.serializer(), rawBody)
            } catch (_: Exception) {
                null
            }
        attemptListener.onAttempt(TutorAttemptTrace(attempt, status, errorBody?.error?.message))
        // Gemini answers a wrong key with 400 and "API key not valid" / API_KEY_INVALID.
        val rejectedKey =
            status == HTTP_BAD_REQUEST &&
                (
                    errorBody?.error?.message?.contains("API key", ignoreCase = true) == true ||
                        errorBody?.error?.details?.any { it.reason == "API_KEY_INVALID" } == true
                )
        return when {
            status == HTTP_UNAUTHORIZED ||
                status == HTTP_FORBIDDEN ||
                rejectedKey -> TutorError.InvalidKey
            status == HTTP_TOO_MANY_REQUESTS -> TutorError.RateLimited
            status == HTTP_NOT_FOUND -> TutorError.ModelRetired
            status == HTTP_REQUEST_TIMEOUT || status >= HTTP_SERVER_ERROR -> TutorError.Unavailable
            else -> TutorError.Malformed
        }
    }

    private companion object {
        private const val MAX_ATTEMPTS = 3
        private const val BACKOFF_MILLIS = 500L
        private val BLOCKED_FINISH_REASONS =
            setOf("SAFETY", "PROHIBITED_CONTENT", "BLOCKLIST", "RECITATION", "SPII")
        private const val HTTP_BAD_REQUEST = 400
        private const val HTTP_UNAUTHORIZED = 401
        private const val HTTP_FORBIDDEN = 403
        private const val HTTP_NOT_FOUND = 404
        private const val HTTP_REQUEST_TIMEOUT = 408
        private const val HTTP_TOO_MANY_REQUESTS = 429
        private const val HTTP_SERVER_ERROR = 500
    }
}

/** A connection that was made and then timed out is Gemini's fault, not a missing network. */
private fun Exception.toTutorError(): TutorError =
    if (this is HttpRequestTimeoutException || this is SocketTimeoutException) {
        TutorError.Unavailable
    } else {
        TutorError.Network
    }

internal sealed interface AttemptOutcome<out T> {
    data class Success<T>(
        val reply: T,
    ) : AttemptOutcome<T>

    data class Failure(
        val error: TutorError,
        val retryable: Boolean,
        val usage: TokenUsage? = null,
    ) : AttemptOutcome<Nothing>
}

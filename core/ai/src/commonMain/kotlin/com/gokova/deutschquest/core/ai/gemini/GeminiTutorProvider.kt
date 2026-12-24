package com.gokova.deutschquest.core.ai.gemini

import com.gokova.deutschquest.core.ai.domain.TutorError
import com.gokova.deutschquest.core.ai.domain.TutorException
import com.gokova.deutschquest.core.ai.domain.TutorProvider
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.ai.domain.TutorRequest
import com.gokova.deutschquest.core.ai.domain.TutorTurn
import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import com.gokova.deutschquest.core.ai.prompt.PromptFrameBuilder
import com.gokova.deutschquest.core.security.ApiKeyStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.milliseconds

/** The only v1 [TutorProvider] implementation (AD-4): Gemini over Ktor, key in a header only. */
class GeminiTutorProvider(
    private val apiKeyStore: ApiKeyStore,
    private val promptFrameBuilder: PromptFrameBuilder = PromptFrameBuilder(),
    engine: HttpClientEngine = platformHttpEngine(),
    private val modelId: String = GeminiConfig.MODEL_ID,
    private val attemptListener: TutorAttemptListener = TutorAttemptListener {},
) : TutorProvider {
    private val json =
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }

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

    override suspend fun reply(request: TutorRequest): Result<TutorReply> {
        val key = loadKey() ?: return Result.failure(TutorException(TutorError.InvalidKey))
        return when (val outcome = attemptWithRetries(key, buildRequestBody(request))) {
            is AttemptOutcome.Success -> Result.success(outcome.reply)
            is AttemptOutcome.Failure -> Result.failure(TutorException(outcome.error))
        }
    }

    /**
     * A missing, blank, or unreadable key counts as no usable key. So does one with characters a
     * header cannot carry: Ktor's rejection message would quote the key into the trace (INV-7).
     */
    private suspend fun loadKey(): String? =
        try {
            apiKeyStore.load()?.trim()?.takeIf { key ->
                key.isNotEmpty() && key.all { it in PRINTABLE_ASCII }
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            null
        }

    private suspend fun attemptWithRetries(
        key: String,
        body: GeminiRequest,
    ): AttemptOutcome {
        var outcome: AttemptOutcome = AttemptOutcome.Failure(TutorError.Network, retryable = false)
        for (attemptIndex in 0 until MAX_ATTEMPTS) {
            outcome = attemptOnce(key, body, attemptIndex + 1)
            val failure = outcome as? AttemptOutcome.Failure
            val isLastAttempt = attemptIndex == MAX_ATTEMPTS - 1
            if (outcome is AttemptOutcome.Success || failure?.retryable != true || isLastAttempt) {
                break
            }
            delay((BACKOFF_MILLIS * (attemptIndex + 1)).milliseconds)
        }
        return outcome
    }

    private suspend fun attemptOnce(
        key: String,
        body: GeminiRequest,
        attempt: Int,
    ): AttemptOutcome {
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
                return AttemptOutcome.Failure(TutorError.Network, retryable = true)
            }
        return handleResponse(response, attempt)
    }

    private suspend fun handleResponse(
        response: HttpResponse,
        attempt: Int,
    ): AttemptOutcome {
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
            decodeSuccessBody(rawBody, status, attempt)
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

    private fun decodeSuccessBody(
        rawBody: String,
        status: Int,
        attempt: Int,
    ): AttemptOutcome =
        try {
            val parsed = json.decodeFromString(GeminiResponse.serializer(), rawBody)
            attemptListener.onAttempt(TutorAttemptTrace(attempt, status, parsed.replyText()))
            parseTutorReply(parsed)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            attemptListener.onAttempt(TutorAttemptTrace(attempt, status, rawBody))
            AttemptOutcome.Failure(TutorError.Malformed, retryable = false)
        }

    private fun parseTutorReply(response: GeminiResponse): AttemptOutcome {
        val finishReason = response.candidates.firstOrNull()?.finishReason
        if (response.promptFeedback?.blockReason != null ||
            finishReason in BLOCKED_FINISH_REASONS
        ) {
            return AttemptOutcome.Failure(TutorError.Blocked, retryable = false)
        }
        val reply = response.replyText()?.let { parseReplyText(json, it, response) }
        return if (reply == null) {
            AttemptOutcome.Failure(TutorError.Malformed, retryable = false)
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
            status == HTTP_REQUEST_TIMEOUT || status >= HTTP_SERVER_ERROR -> TutorError.Network
            else -> TutorError.Malformed
        }
    }

    private fun buildRequestBody(request: TutorRequest): GeminiRequest {
        val systemInstruction =
            promptFrameBuilder.build(
                exerciseType = request.exerciseType,
                options = request.options,
                practiceData = request.practiceData,
                tutorLanguage = request.tutorLanguage,
            )
        val startTurn = TutorTurn(TutorTurnRole.USER, SYNTHETIC_START_TURN_TEXT)
        // Every call starts with the start turn, so the history never opens with a model turn.
        val history = listOf(startTurn) + request.history
        val generationConfig =
            GeminiGenerationConfig(
                responseMimeType = RESPONSE_MIME_TYPE,
                responseSchema = buildTutorReplyResponseSchema(),
                maxOutputTokens = GeminiConfig.MAX_OUTPUT_TOKENS,
                thinkingConfig = GeminiThinkingConfig(GeminiConfig.THINKING_LEVEL),
            )
        val instructionContent =
            GeminiRequestContent(parts = listOf(GeminiRequestPart(systemInstruction)))
        return GeminiRequest(
            systemInstruction = instructionContent,
            contents = history.map { it.toGeminiContent() },
            generationConfig = generationConfig,
        )
    }

    companion object {
        /** AD-23: the fixed user turn that opens every request, never stored as a message. */
        const val SYNTHETIC_START_TURN_TEXT = "Start the exercise."
        private const val RESPONSE_MIME_TYPE = "application/json"
        private const val MAX_ATTEMPTS = 3
        private const val BACKOFF_MILLIS = 500L
        private val PRINTABLE_ASCII = '!'..'~'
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

private sealed interface AttemptOutcome {
    data class Success(
        val reply: TutorReply,
    ) : AttemptOutcome

    data class Failure(
        val error: TutorError,
        val retryable: Boolean,
    ) : AttemptOutcome
}

package com.gokova.deutschquest.core.ai.gemini

import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.SuggestionRequest
import com.gokova.deutschquest.core.ai.domain.Suggestions
import com.gokova.deutschquest.core.ai.domain.TutorError
import com.gokova.deutschquest.core.ai.domain.TutorException
import com.gokova.deutschquest.core.ai.domain.TutorProvider
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.ai.domain.TutorRequest
import com.gokova.deutschquest.core.ai.domain.TutorTurn
import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import com.gokova.deutschquest.core.ai.domain.toSingleLine
import com.gokova.deutschquest.core.ai.prompt.PromptFrameBuilder
import com.gokova.deutschquest.core.ai.prompt.buildSuggestionInstruction
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.core.security.ApiKeyStore
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/** The only v1 [TutorProvider] implementation (AD-4): Gemini over Ktor. */
class GeminiTutorProvider(
    private val apiKeyStore: ApiKeyStore,
    private val promptFrameBuilder: PromptFrameBuilder = PromptFrameBuilder(),
    engine: HttpClientEngine = platformHttpEngine(),
    modelId: String = GeminiConfig.MODEL_ID,
    attemptListener: TutorAttemptListener = TutorAttemptListener {},
) : TutorProvider {
    private val json =
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    private val transport = GeminiTransport(json, engine, modelId, attemptListener)

    override suspend fun reply(request: TutorRequest): Result<TutorReply> =
        call(buildRequestBody(request)) { text, response ->
            parseReplyText(json, text, response)
        }

    override suspend fun suggest(request: SuggestionRequest): Result<Suggestions> {
        val body =
            geminiRequest(
                instruction = buildSuggestionInstruction(request),
                history = listOf(TutorTurn(TutorTurnRole.USER, SUGGESTION_TURN_TEXT)),
                schema = buildSuggestionResponseSchema(),
            )
        return call(body) { text, response -> parseSuggestionsText(json, text, response) }
    }

    private suspend fun <T : Any> call(
        body: GeminiRequest,
        parse: (String, GeminiResponse) -> T?,
    ): Result<T> {
        val key = loadKey() ?: return Result.failure(TutorException(TutorError.InvalidKey))
        return when (val outcome = transport.send(key, body, parse)) {
            is AttemptOutcome.Success -> Result.success(outcome.reply)
            is AttemptOutcome.Failure ->
                Result.failure(TutorException(outcome.error, outcome.usage))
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

    private fun buildRequestBody(request: TutorRequest): GeminiRequest {
        val instruction =
            promptFrameBuilder.build(
                exerciseType = request.exerciseType,
                options = request.options,
                practiceData = request.practiceData,
                tutorLanguage = request.tutorLanguage,
            )
        val startTurn = TutorTurn(TutorTurnRole.USER, startTurnText(request.options))
        // Every call starts with the start turn, so the history never opens with a model turn.
        return geminiRequest(
            instruction = instruction,
            history = listOf(startTurn) + request.history,
            schema = buildTutorReplyResponseSchema(),
        )
    }

    /** The fixed start turn (AD-23), followed by the learner's topic and focus, if chosen. */
    private fun startTurnText(options: SessionOptions): String =
        listOfNotNull(
            SYNTHETIC_START_TURN_TEXT,
            options.topic?.let { "Topic: ${it.toSingleLine()}" },
            options.focus?.let { "Grammar focus: ${focusWords(it)}" },
        ).joinToString("\n")

    /** A preset focus is stored as a mistake-category code; the tutor gets it in words. */
    private fun focusWords(focus: String): String =
        MistakeCategory.fromCode(focus)?.code?.lowercase()?.replace('_', ' ')
            ?: focus.toSingleLine()

    private fun geminiRequest(
        instruction: String,
        history: List<TutorTurn>,
        schema: JsonObject,
    ): GeminiRequest {
        val generationConfig =
            GeminiGenerationConfig(
                responseMimeType = RESPONSE_MIME_TYPE,
                responseSchema = schema,
                maxOutputTokens = GeminiConfig.MAX_OUTPUT_TOKENS,
                thinkingConfig = GeminiThinkingConfig(GeminiConfig.THINKING_LEVEL),
            )
        return GeminiRequest(
            systemInstruction =
                GeminiRequestContent(parts = listOf(GeminiRequestPart(instruction))),
            contents = history.map { it.toGeminiContent() },
            generationConfig = generationConfig,
        )
    }

    companion object {
        /** AD-23: the fixed text that opens a tutor turn request, never stored as a message. */
        const val SYNTHETIC_START_TURN_TEXT = "Start the exercise."
        private const val SUGGESTION_TURN_TEXT = "Suggest topics and grammar focuses."
        private const val RESPONSE_MIME_TYPE = "application/json"
        private val PRINTABLE_ASCII = '!'..'~'
    }
}

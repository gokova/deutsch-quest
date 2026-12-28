package com.gokova.deutschquest.core.ai.gemini

import com.gokova.deutschquest.core.ai.domain.TutorTurn
import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
internal data class GeminiRequest(
    val systemInstruction: GeminiRequestContent,
    val contents: List<GeminiRequestContent>,
    val generationConfig: GeminiGenerationConfig,
)

@Serializable
internal data class GeminiRequestContent(
    val role: String? = null,
    val parts: List<GeminiRequestPart>,
)

@Serializable
internal data class GeminiRequestPart(
    val text: String,
)

@Serializable
internal data class GeminiContent(
    val role: String? = null,
    val parts: List<GeminiPart> = emptyList(),
)

@Serializable
internal data class GeminiPart(
    val text: String = "",
    val thought: Boolean = false,
)

@Serializable
internal data class GeminiThinkingConfig(
    val thinkingLevel: String,
)

@Serializable
internal data class GeminiGenerationConfig(
    val responseMimeType: String,
    val responseSchema: JsonObject,
    val maxOutputTokens: Int,
    val thinkingConfig: GeminiThinkingConfig,
)

@Serializable
internal data class GeminiResponse(
    val candidates: List<GeminiCandidate> = emptyList(),
    val usageMetadata: GeminiUsageMetadata? = null,
    val promptFeedback: GeminiPromptFeedback? = null,
)

@Serializable
internal data class GeminiCandidate(
    val content: GeminiContent? = null,
    val finishReason: String? = null,
)

@Serializable
internal data class GeminiUsageMetadata(
    val promptTokenCount: Long = 0,
    val candidatesTokenCount: Long = 0,
    val thoughtsTokenCount: Long = 0,
)

@Serializable
internal data class GeminiPromptFeedback(
    val blockReason: String? = null,
)

@Serializable
internal data class GeminiErrorEnvelope(
    val error: GeminiErrorBody? = null,
)

@Serializable
internal data class GeminiErrorBody(
    val code: Int = 0,
    val message: String = "",
    val status: String = "",
    val details: List<GeminiErrorDetail> = emptyList(),
)

@Serializable
internal data class GeminiErrorDetail(
    val reason: String = "",
)

internal fun GeminiResponse.replyText(): String? =
    candidates
        .firstOrNull()
        ?.content
        ?.parts
        ?.filterNot { it.thought }
        ?.joinToString("") { it.text }
        ?.ifEmpty { null }

internal fun TutorTurn.toGeminiContent(): GeminiRequestContent =
    GeminiRequestContent(
        role = if (role == TutorTurnRole.USER) "user" else "model",
        parts = listOf(GeminiRequestPart(text)),
    )

/** The flat JSON shape that must match [com.gokova.deutschquest.core.ai.domain.TutorReply]. */
@Serializable
internal data class TutorReplyDto(
    val text: String,
    val pinned: String,
    val topic: String,
    val targetWords: List<String>,
    val items: List<ReplyItemDto>,
    val grades: List<ReplyGradeDto>,
    val words: List<ReplyWordDto>,
)

@Serializable
internal data class SuggestionsDto(
    val topics: List<String>,
    val focuses: List<String>,
)

@Serializable
internal data class ReplyItemDto(
    val id: String,
    val level: String,
)

@Serializable
internal data class ReplyGradeDto(
    val itemId: String,
    val correct: Boolean,
    val score: Int? = null,
    val correctAnswer: String,
    val userAnswer: String,
    val reason: String,
    val mistakeCategory: String? = null,
)

@Serializable
internal data class ReplyWordDto(
    val normalForm: String,
    @SerialName("wordClass") val wordClass: String,
)

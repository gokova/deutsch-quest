package com.gokova.deutschquest.core.ai.gemini

import com.gokova.deutschquest.core.ai.domain.toSingleLines
import com.gokova.deutschquest.core.ai.domain.ReplyGrade
import com.gokova.deutschquest.core.ai.domain.ReplyItem
import com.gokova.deutschquest.core.ai.domain.ReplyWord
import com.gokova.deutschquest.core.ai.domain.Suggestions
import com.gokova.deutschquest.core.ai.domain.TokenUsage
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.core.model.WordClass

import kotlinx.serialization.json.Json

internal fun parseReplyText(
    json: Json,
    text: String,
    response: GeminiResponse,
): TutorReply? {
    return try {
        json.decodeFromString(TutorReplyDto.serializer(), text).toDomain(response.tokenUsage())
    } catch (_: Exception) {
        null
    }
}

private const val MAX_SUGGESTIONS = 5

internal fun parseSuggestionsText(
    json: Json,
    text: String,
    response: GeminiResponse,
): Suggestions? =
    try {
        val dto = json.decodeFromString(SuggestionsDto.serializer(), text)
        Suggestions(dto.topics.toChips(), dto.focuses.toChips(), response.tokenUsage())
    } catch (_: Exception) {
        null
    }

private fun List<String>.toChips(): List<String> =
    toSingleLines().distinct().take(MAX_SUGGESTIONS)

internal fun GeminiResponse.tokenUsage(): TokenUsage =
    TokenUsage(
        inputTokens = usageMetadata?.promptTokenCount ?: 0,
        outputTokens =
            (usageMetadata?.candidatesTokenCount ?: 0) +
                (usageMetadata?.thoughtsTokenCount ?: 0),
    )

internal fun TutorReplyDto.toDomain(usage: TokenUsage): TutorReply =
    TutorReply(
        text = text,
        pinned = pinned.withUniformGaps(items.map { it.id }.toSet()),
        topic = topic,
        targetWords = targetWords,
        items = items.map { it.toDomain() },
        grades = grades.map { it.toDomain() },
        words = words.filter { it.normalForm.isNotBlank() }.map { it.toDomain() },
        usage = usage,
    )

private fun ReplyItemDto.toDomain(): ReplyItem {
    if (id.isBlank()) throw MalformedTutorReplyException("Blank item id")
    val resolvedLevel =
        Level.fromCode(level) ?: throw MalformedTutorReplyException("Unknown level: $level")
    return ReplyItem(id = id, level = resolvedLevel)
}

private fun ReplyGradeDto.toDomain(): ReplyGrade {
    if (itemId.isBlank()) throw MalformedTutorReplyException("Blank grade itemId")
    // Whether a wrong grade must carry a category, and a reason must be non-empty, are ledger
    // rules (L7) that TurnPolicy enforces with a Reject, not a parse failure here: this mapper
    // only rejects a reply the domain enums cannot represent at all.
    val category =
        mistakeCategory?.let {
            MistakeCategory.fromCode(it)
                ?: throw MalformedTutorReplyException("Unknown mistake category: $it")
        }
    return ReplyGrade(
        itemId = itemId,
        correct = correct,
        score = score,
        correctAnswer = correctAnswer,
        userAnswer = userAnswer,
        reason = reason,
        mistakeCategory = category,
    )
}

private fun ReplyWordDto.toDomain(): ReplyWord {
    val resolvedWordClass =
        WordClass.fromCode(wordClass)
            ?: throw MalformedTutorReplyException("Unknown word class: $wordClass")
    return ReplyWord(normalForm = normalForm, wordClass = resolvedWordClass)
}

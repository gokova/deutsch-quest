package com.gokova.deutschquest.core.ai.gemini

import com.gokova.deutschquest.core.ai.domain.ReplyGrade
import com.gokova.deutschquest.core.ai.domain.ReplyItem
import com.gokova.deutschquest.core.ai.domain.ReplyWord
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
    val usage =
        TokenUsage(
            inputTokens = response.usageMetadata?.promptTokenCount ?: 0,
            outputTokens =
                (response.usageMetadata?.candidatesTokenCount ?: 0) +
                    (response.usageMetadata?.thoughtsTokenCount ?: 0),
        )
    return try {
        json.decodeFromString(TutorReplyDto.serializer(), text).toDomain(usage)
    } catch (_: Exception) {
        null
    }
}

internal fun TutorReplyDto.toDomain(usage: TokenUsage): TutorReply =
    TutorReply(
        text = text,
        pinned = pinned,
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

package com.gokova.deutschquest.core.ai.domain

import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.core.model.WordClass

/**
 * The Tutor reply schema (AD-5, AD-24). Every field is required by the schema; an unused part
 * is empty, so the app never guesses whether a field was left out.
 */
data class TutorReply(
    val text: String,
    val pinned: String,
    val topic: String,
    val targetWords: List<String>,
    val items: List<ReplyItem>,
    val grades: List<ReplyGrade>,
    val words: List<ReplyWord>,
    val usage: TokenUsage,
)

data class ReplyItem(
    val id: String,
    val level: Level,
)

data class ReplyGrade(
    val itemId: String,
    val correct: Boolean,
    val score: Int?,
    val correctAnswer: String,
    val userAnswer: String,
    val reason: String,
    val mistakeCategory: MistakeCategory?,
)

data class ReplyWord(
    val normalForm: String,
    val wordClass: WordClass,
)

/** Token usage for the call that produced the reply (AD-14, OKR-8). */
data class TokenUsage(
    val inputTokens: Long,
    val outputTokens: Long,
)

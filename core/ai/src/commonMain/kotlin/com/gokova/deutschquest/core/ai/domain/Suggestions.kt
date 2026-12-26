package com.gokova.deutschquest.core.ai.domain

import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.core.model.TutorLanguage

/**
 * Asks for the next session's topic and grammar-focus chips. Carries no answers or messages
 * (INV-8); a recent topic can be the tutor's echo of a topic the learner typed.
 */
data class SuggestionRequest(
    val levels: List<Level>,
    val tutorLanguage: TutorLanguage,
    val recentTopics: List<String>,
    val mistakeCategories: List<MistakeCategory>,
)

data class Suggestions(
    val topics: List<String>,
    val focuses: List<String>,
    val usage: TokenUsage = TokenUsage(0, 0),
)

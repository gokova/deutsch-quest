package com.gokova.deutschquest.core.ai.prompt

import com.gokova.deutschquest.core.ai.domain.PracticeData
import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.TutorLanguage

/**
 * Builds the system instruction from the five-layer frame (AD-7): tutor rules, exercise rules,
 * session options, practice data, in that order. User text never enters this frame; it only
 * ever goes in user turns.
 */
class PromptFrameBuilder {
    fun build(
        exerciseType: ExerciseType,
        options: SessionOptions,
        practiceData: PracticeData,
        tutorLanguage: TutorLanguage,
    ): String {
        val exerciseRules =
            when (exerciseType) {
                ExerciseType.LUECKENTEXT -> LUECKENTEXT_RULES
            }
        return listOf(
            TUTOR_RULES.trim(),
            exerciseRules.trim(),
            sessionOptionsLayer(options, tutorLanguage),
            practiceDataLayer(practiceData),
        ).joinToString(separator = "\n\n")
    }

    private fun sessionOptionsLayer(
        options: SessionOptions,
        tutorLanguage: TutorLanguage,
    ): String {
        val levels = options.levels.joinToString(separator = "+") { it.code }
        val mode = if (options.mode == PracticeMode.HARD) "Hard" else "Standard"
        return """
            Session options:
            - Reply in ${tutorLanguage.displayName}.
            - Target CEFR level(s): $levels.
            - Number of items: ${options.itemCount}.
            - Mode: $mode.
            - Topic: tutor's choice.
            """.trimIndent()
    }

    private fun practiceDataLayer(practiceData: PracticeData): String {
        val topics =
            sanitize(
                practiceData.recentTopics,
            ).ifEmpty { listOf("none") }.joinToString(", ")
        val words =
            sanitize(practiceData.recentTargetWords).ifEmpty { listOf("none") }.joinToString(", ")
        return """
            Practice data (avoid repeating these from the learner's recent sessions):
            - Recent topics: $topics.
            - Recent target words: $words.
            """.trimIndent()
    }

    private fun sanitize(values: List<String>): List<String> =
        values
            .map { it.replace(LINE_AND_CONTROL_CHARS, " ").trim().take(MAX_PRACTICE_VALUE_CHARS) }
            .filter { it.isNotEmpty() }

    private companion object {
        const val MAX_PRACTICE_VALUE_CHARS = 80
        val LINE_AND_CONTROL_CHARS = Regex("[\\s\\u0000-\\u001F\\u007F-\\u009F\\u2028\\u2029]+")
    }
}

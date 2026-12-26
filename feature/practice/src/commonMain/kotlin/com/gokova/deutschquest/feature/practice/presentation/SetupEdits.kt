package com.gokova.deutschquest.feature.practice.presentation

import com.gokova.deutschquest.core.ai.domain.MAX_VALUE_CHARS
import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.feature.practice.domain.model.SetupData
import com.gokova.deutschquest.feature.practice.domain.toggled

private val PRESET_FOCUSES =
    listOf(
        MistakeCategory.CASE_ENDINGS,
        MistakeCategory.ADJECTIVE_ENDINGS,
        MistakeCategory.PREPOSITIONS_AND_CASE,
        MistakeCategory.VERB_CONJUGATION,
        MistakeCategory.GENDER_AND_ARTICLES,
    ).map { it.code }

/** A last choice that is no longer suggested still shows as its own selected chip. */
internal fun SetupData.toSetupContent(): SetupUiState.Content =
    SetupUiState.Content(
        options = options,
        focusChips = focuses.ifEmpty { PRESET_FOCUSES }.including(options.focus),
        topicChips = topics.including(options.topic),
    )

private fun List<String>.including(selected: String?): List<String> =
    if (selected == null || selected in this) this else this + selected

internal fun SetupUiState.Content.withLevel(level: Level) =
    copy(options = options.copy(levels = options.levels.toggled(level)))

internal fun SetupUiState.Content.withCount(count: Int) =
    copy(options = options.copy(itemCount = count))

internal fun SetupUiState.Content.withMode(mode: PracticeMode) =
    copy(options = options.copy(mode = mode))

/** Null is "Tutor picks". */
internal fun SetupUiState.Content.withFocus(focus: String?) =
    copy(options = options.copy(focus = focus), customFocus = null)

internal fun SetupUiState.Content.withTopic(topic: String?) =
    copy(options = options.copy(topic = topic), customTopic = null)

internal fun SetupUiState.Content.withCustomFocus(text: String) =
    copy(options = options.copy(focus = null), customFocus = text.asCustomText())

internal fun SetupUiState.Content.withCustomTopic(text: String) =
    copy(options = options.copy(topic = null), customTopic = text.asCustomText())

private val CUSTOM_LINE_BREAKS =
    Regex("[\\r\\n\\u0000-\\u001F\\u007F-\\u009F\\u2028\\u2029]+")

private fun String.asCustomText() = replace(CUSTOM_LINE_BREAKS, " ").take(MAX_VALUE_CHARS)

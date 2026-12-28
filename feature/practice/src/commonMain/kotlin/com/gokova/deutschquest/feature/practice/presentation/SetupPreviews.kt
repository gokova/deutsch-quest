package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.feature.practice.domain.model.DEFAULT_SESSION_OPTIONS

private val sampleSetup =
    SetupUiState.Content(
        options = DEFAULT_SESSION_OPTIONS,
        focusChips = listOf("CASE_ENDINGS", "VERB_CONJUGATION"),
        topicChips = emptyList(),
        customTopic = "",
    )

@Preview
@Composable
private fun SetupDarkPreview() {
    DeutschQuestTheme(darkTheme = true) {
        Surface { SetupSheetContent(sampleSetup, SetupActions()) }
    }
}

@Preview
@Composable
private fun SetupLightPreview() {
    DeutschQuestTheme(darkTheme = false) {
        Surface { SetupSheetContent(sampleSetup, SetupActions()) }
    }
}

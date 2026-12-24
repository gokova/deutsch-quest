package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme

@Composable
private fun PracticePreview(darkTheme: Boolean) {
    DeutschQuestTheme(darkTheme = darkTheme) {
        PracticeScreen(
            hasKey = true,
            onOpenSettings = {},
            onStartLueckentext = {},
            onNoKeyTileTap = {},
        )
    }
}

@Preview
@Composable
private fun PracticeDarkPreview() = PracticePreview(darkTheme = true)

@Preview
@Composable
private fun PracticeLightPreview() = PracticePreview(darkTheme = false)

package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.feature.practice.domain.model.DEFAULT_SESSION_OPTIONS

@Composable
private fun SessionPartsPreview(darkTheme: Boolean) {
    DeutschQuestTheme(darkTheme = darkTheme) {
        Surface {
            Column {
                SessionHeader(options = DEFAULT_SESSION_OPTIONS, onBack = {})
                KeepPractisingChips(actions = KeepPractisingActions())
            }
        }
    }
}

@Preview
@Composable
private fun SessionPartsDarkPreview() = SessionPartsPreview(darkTheme = true)

@Preview
@Composable
private fun SessionPartsLightPreview() = SessionPartsPreview(darkTheme = false)

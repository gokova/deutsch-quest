package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.feature.onboarding.domain.model.MaskedApiKey

private const val PREVIEW_KEY = "preview-key-0123456789"

@Composable
private fun ApiKeyPreview(darkTheme: Boolean) {
    DeutschQuestTheme(darkTheme = darkTheme) {
        ApiKeyContent(
            uiState =
                ApiKeyUiState.Content(
                    input = "",
                    maskedKey = MaskedApiKey.of(PREVIEW_KEY).display,
                ),
            actions = ApiKeyActions(),
        )
    }
}

@Preview
@Composable
private fun ApiKeyDarkPreview() = ApiKeyPreview(darkTheme = true)

@Preview
@Composable
private fun ApiKeyLightPreview() = ApiKeyPreview(darkTheme = false)

package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference

@Composable
private fun SettingsPreview(darkTheme: Boolean) {
    DeutschQuestTheme(darkTheme = darkTheme) {
        SettingsContent(
            uiState =
                SettingsUiState(
                    tutorLanguage = AppLanguage.ENGLISH,
                    theme = ThemePreference.SYSTEM,
                    maskedKey = "••••••••1111",
                    showsInterfaceLanguageRow = true,
                ),
            actions = SettingsActions(onShowByok = {}),
        )
    }
}

@Preview
@Composable
private fun SettingsDarkPreview() = SettingsPreview(darkTheme = true)

@Preview
@Composable
private fun SettingsLightPreview() = SettingsPreview(darkTheme = false)

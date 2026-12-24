package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage

@Composable
private fun OnboardingLanguagesPreview(darkTheme: Boolean) {
    DeutschQuestTheme(darkTheme = darkTheme) {
        OnboardingLanguagesContent(
            tutorLanguage = AppLanguage.ENGLISH,
            onTutorLanguageSelected = {},
            onNext = {},
        )
    }
}

@Preview
@Composable
private fun OnboardingLanguagesDarkPreview() = OnboardingLanguagesPreview(darkTheme = true)

@Preview
@Composable
private fun OnboardingLanguagesLightPreview() = OnboardingLanguagesPreview(darkTheme = false)

@Composable
private fun OnboardingDonePreview(darkTheme: Boolean) {
    DeutschQuestTheme(darkTheme = darkTheme) {
        OnboardingDoneContent(
            uiState = OnboardingDoneUiState(),
            onDoneTapped = {},
        )
    }
}

@Preview
@Composable
private fun OnboardingDoneDarkPreview() = OnboardingDonePreview(darkTheme = true)

@Preview
@Composable
private fun OnboardingDoneLightPreview() = OnboardingDonePreview(darkTheme = false)

@Composable
private fun ByokDialogPreview(darkTheme: Boolean) {
    DeutschQuestTheme(darkTheme = darkTheme) {
        ByokDialog(onDismissRequest = {}, onAddKey = {}, onNotNow = {})
    }
}

@Preview
@Composable
private fun ByokDialogDarkPreview() = ByokDialogPreview(darkTheme = true)

@Preview
@Composable
private fun ByokDialogLightPreview() = ByokDialogPreview(darkTheme = false)

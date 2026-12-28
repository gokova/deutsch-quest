package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme

private val sampleContent =
    SessionUiState.Content(
        pinnedText = "Berlin ist (1)___ Hauptstadt.\n\nWortbank: die, der, das",
        messages =
            listOf(
                ChatMessageUi(fromUser = false, text = "Fill in blank 1."),
                ChatMessageUi(fromUser = true, text = "1: der"),
                ChatMessageUi(
                    fromUser = false,
                    text = "Good try.",
                    grades =
                        listOf(
                            GradeRowUi(
                                itemId = "1",
                                correct = false,
                                correctAnswer = "die",
                                userAnswer = "der",
                                reason = "Hauptstadt is feminine.",
                                category = MistakeCategory.GENDER_AND_ARTICLES,
                            ),
                        ),
                ),
            ),
        isSending = false,
        isFinished = true,
        summary =
            SessionSummaryUi(
                correctCount = 0,
                totalCount = 1,
                perLevel = listOf(LevelScoreUi(Level.A1, 0, 1)),
                mistakeCounts = listOf(MistakeCountUi(MistakeCategory.GENDER_AND_ARTICLES, 1)),
            ),
    )

@Preview
@Composable
private fun SessionDarkPreview() {
    DeutschQuestTheme(darkTheme = true) {
        Surface { SessionContent(sampleContent, SessionActions({}, {})) }
    }
}

@Preview
@Composable
private fun SessionLightPreview() {
    DeutschQuestTheme(darkTheme = false) {
        Surface { SessionContent(sampleContent, SessionActions({}, {})) }
    }
}

@Preview
@Composable
private fun SessionOpeningDarkPreview() {
    DeutschQuestTheme(darkTheme = true) {
        Surface { SessionContent(SessionUiState.Opening, SessionActions({}, {})) }
    }
}

@Preview
@Composable
private fun SessionOpenFailedDarkPreview() {
    DeutschQuestTheme(darkTheme = true) {
        Surface { SessionContent(SessionUiState.OpenFailed(), SessionActions({}, {})) }
    }
}

@Preview
@Composable
private fun SessionOpenFailedLightPreview() {
    DeutschQuestTheme(darkTheme = false) {
        Surface { SessionContent(SessionUiState.OpenFailed(), SessionActions({}, {})) }
    }
}

@Preview
@Composable
private fun SessionKeyRejectedDarkPreview() {
    val failed =
        sampleContent.copy(
            isFinished = false,
            summary = null,
            failure = SessionFailure.KEY_REJECTED,
        )
    DeutschQuestTheme(darkTheme = true) {
        Surface { SessionContent(failed, SessionActions({}, {})) }
    }
}

@Preview
@Composable
private fun SessionKeyRejectedLightPreview() {
    val failed =
        sampleContent.copy(
            isFinished = false,
            summary = null,
            failure = SessionFailure.KEY_REJECTED,
        )
    DeutschQuestTheme(darkTheme = false) {
        Surface { SessionContent(failed, SessionActions({}, {})) }
    }
}

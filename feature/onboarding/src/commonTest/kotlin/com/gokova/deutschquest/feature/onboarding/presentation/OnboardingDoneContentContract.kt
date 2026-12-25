package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
abstract class OnboardingDoneContentContract {
    @Test
    fun readyState_tappingDone_triggersCallback() =
        runComposeUiTest {
            var taps = 0
            setContent {
                DeutschQuestTheme {
                    OnboardingDoneContent(
                        uiState = OnboardingDoneUiState(),
                        onDoneTapped = { taps++ },
                    )
                }
            }

            onNodeWithTag(ONBOARDING_DONE_ERROR_TAG).assertDoesNotExist()
            onNodeWithTag(ONBOARDING_DONE_TAG).assertIsEnabled().performClick()

            assertEquals(1, taps)
        }

    @Test
    fun savingState_disablesDoneButton() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    OnboardingDoneContent(
                        uiState = OnboardingDoneUiState(isSaving = true),
                        onDoneTapped = {},
                    )
                }
            }

            onNodeWithTag(ONBOARDING_DONE_TAG).assertIsNotEnabled()
        }

    @Test
    fun saveFailedState_showsErrorAndKeepsDoneEnabled() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    OnboardingDoneContent(
                        uiState = OnboardingDoneUiState(saveFailed = true),
                        onDoneTapped = {},
                    )
                }
            }

            onNodeWithTag(ONBOARDING_DONE_ERROR_TAG).assertExists()
            onNodeWithTag(ONBOARDING_DONE_TAG).assertIsEnabled()
        }
}

package com.gokova.deutschquest.navigation

import androidx.activity.ComponentDialog
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gokova.deutschquest.core.ai.domain.Suggestions
import com.gokova.deutschquest.navigation.fake.FakeApiKeyStore
import com.gokova.deutschquest.navigation.fake.FakeSessionRepository
import com.gokova.deutschquest.navigation.fake.FakeSuggestionRepository
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

// The shared contract exercises button-driven navigation only; the real outside-tap/back-press
// dismissal path is Android-only (an actual android.app.Dialog), so it is covered here instead.
@RunWith(RobolectricTestRunner::class)
class AndroidAppNavHostTest : AppNavHostContract() {
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun tappingOutsideTheByokDialogAfterSkip_justClosesIt_withoutFinishingOnboarding() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(null), onboardingDone = false)
            waitForOne(hasText(ONBOARDING_LANGUAGES_TITLE))
            onNodeWithText(ONBOARDING_NEXT).performClick()
            waitForOne(hasText(SAVE_KEY))

            onNodeWithText(KEY_SKIP).performClick()
            waitForOne(hasText(BYOK_TITLE))

            // Compose's AlertDialog is a ComponentDialog whose cancel() is intentionally a no-op;
            // onBackPressedDispatcher triggers DialogWrapper's OnBackPressedCallback ->
            // onDismissRequest, unlike tapping "Not now" (a distinct callback since pass 5).
            dismissLatestDialog()

            // Dismissing this way must only close the dialog, never finish onboarding.
            waitForOne(hasText(SAVE_KEY))
            onNodeWithText(ONBOARDING_DONE_TITLE).assertDoesNotExist()
            onNodeWithText(BYOK_TITLE).assertDoesNotExist()
        }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun tappingOutsideTheByokDialogFromPracticeTile_closesDialogAndStaysOnPractice() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(null), onboardingDone = true)
            waitForOne(hasText(PRACTICE))

            onNodeWithText(LUECKENTEXT).performClick()
            waitForOne(hasText(BYOK_TITLE))

            dismissLatestDialog()

            waitForOne(hasText(PRACTICE))
            onNodeWithText(BYOK_TITLE).assertDoesNotExist()
            onNodeWithText(SAVE_KEY).assertDoesNotExist()
        }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun tappingOutsideTheByokDialogFromHelp_closesDialogAndStaysOnKeyStep() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(null), onboardingDone = false)
            waitForOne(hasText(ONBOARDING_LANGUAGES_TITLE))
            onNodeWithText(ONBOARDING_NEXT).performClick()
            waitForOne(hasText(SAVE_KEY))

            onNodeWithContentDescription(KEY_BYOK_HELP_DESCRIPTION).performClick()
            waitForOne(hasText(BYOK_TITLE))

            dismissLatestDialog()

            waitForOne(hasText(SAVE_KEY))
            onNodeWithText(BYOK_TITLE).assertDoesNotExist()
            onNodeWithText(ONBOARDING_DONE_TITLE).assertDoesNotExist()
        }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun dismissingTheSetupSheet_closesIt_andResetsEditsOnReopen() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(TYPED_KEY), onboardingDone = true)
            waitForOne(hasText(PRACTICE))

            onNodeWithText(LUECKENTEXT).performClick()
            waitForOne(hasText("Start"))
            onNodeWithText("B2").performScrollTo().performClick()
            onNodeWithText("B2").assertIsSelected()

            dismissLatestDialog()
            waitUntil(timeoutMillis = 5_000L) {
                onAllNodes(hasText("Start")).fetchSemanticsNodes().isEmpty()
            }

            onNodeWithText(LUECKENTEXT).performClick()
            waitForOne(hasText("Start"))
            onNodeWithText("A1").assertIsSelected()
            onNodeWithText("B2").assertIsNotSelected()
        }

    @OptIn(ExperimentalTestApi::class)
    @Config(qualifiers = "w360dp-h360dp")
    @Test
    fun newTopicOnShortScreen_scrollsSetupSheetToTopicRow() =
        runComposeUiTest {
            finishASession(
                FakeSessionRepository(returnNullSnapshot = false),
                suggestionRepository =
                    FakeSuggestionRepository(Suggestions(listOf("Reisen"), emptyList())),
            )

            tapSummaryChip("New topic")

            waitForOne(hasText("Reisen"))
            onNodeWithText("Reisen").assertIsDisplayed()
            onNodeWithText("Level").assertIsNotDisplayed()
        }

    private fun dismissLatestDialog() {
        (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed()
    }
}

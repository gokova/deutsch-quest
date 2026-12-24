package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Covers all 3 ways [ByokDialog] is opened (E01-REQ-21/22/23); every platform runs it. */
@OptIn(ExperimentalTestApi::class)
abstract class ByokDialogContract {
    @Test
    fun helpCase_withNoActions_showsOnlyGotIt() =
        runComposeUiTest {
            var dismissed = false
            setContent {
                DeutschQuestTheme {
                    ByokDialog(onDismissRequest = { dismissed = true })
                }
            }

            onNodeWithTag(BYOK_GOT_IT_TAG).assertExists()
            onNodeWithTag(BYOK_ADD_KEY_TAG).assertDoesNotExist()
            onNodeWithTag(BYOK_NOT_NOW_TAG).assertDoesNotExist()

            onNodeWithTag(BYOK_GOT_IT_TAG).performClick()

            assertTrue(dismissed)
        }

    @Test
    fun twoActionDialog_addKeyFiresOnAddKeyOnly() =
        runComposeUiTest {
            val calls = mutableListOf<String>()
            setContent {
                DeutschQuestTheme {
                    ByokDialog(
                        onDismissRequest = { calls += "dismiss" },
                        onAddKey = { calls += "add" },
                        onNotNow = { calls += "notNow" },
                    )
                }
            }

            onNodeWithTag(BYOK_ADD_KEY_TAG).assertExists()
            onNodeWithTag(BYOK_NOT_NOW_TAG).assertExists()
            onNodeWithTag(BYOK_GOT_IT_TAG).assertDoesNotExist()

            onNodeWithTag(BYOK_ADD_KEY_TAG).performClick()

            assertEquals(listOf("add"), calls)
        }

    @Test
    fun twoActionDialog_notNowFiresOnNotNowOnly() =
        runComposeUiTest {
            val calls = mutableListOf<String>()
            setContent {
                DeutschQuestTheme {
                    ByokDialog(
                        onDismissRequest = { calls += "dismiss" },
                        onAddKey = { calls += "add" },
                        onNotNow = { calls += "notNow" },
                    )
                }
            }

            onNodeWithTag(BYOK_ADD_KEY_TAG).assertExists()
            onNodeWithTag(BYOK_NOT_NOW_TAG).assertExists()
            onNodeWithTag(BYOK_GOT_IT_TAG).assertDoesNotExist()

            onNodeWithTag(BYOK_NOT_NOW_TAG).performClick()

            assertEquals(listOf("notNow"), calls)
        }
}

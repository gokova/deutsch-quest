package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** Smoke test of the Practice screen; every platform runs it (Android host, iOS simulator). */
@OptIn(ExperimentalTestApi::class)
abstract class PracticeScreenContract {
    @Test
    fun keyAction_isShown() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    PracticeScreen(
                        onOpenKey = {},
                        onStartLueckentext = {},
                    )
                }
            }

            onNodeWithTag(PRACTICE_KEY_ACTION_TAG).assertExists()
        }

    @Test
    fun tappingTheKeyAction_opensTheKeyScreen() =
        runComposeUiTest {
            var opened = 0
            setContent {
                DeutschQuestTheme {
                    PracticeScreen(
                        onOpenKey = { opened++ },
                        onStartLueckentext = {},
                    )
                }
            }

            onNodeWithTag(PRACTICE_KEY_ACTION_TAG).performClick()

            assertEquals(1, opened)
        }

    @Test
    fun lueckentextTile_isShown() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    PracticeScreen(
                        onOpenKey = {},
                        onStartLueckentext = {},
                    )
                }
            }

            onNodeWithTag(PRACTICE_LUECKENTEXT_TILE_TAG).assertExists()
        }

    @Test
    fun tappingTheLueckentextTile_startsASession() =
        runComposeUiTest {
            var started = 0
            setContent {
                DeutschQuestTheme {
                    PracticeScreen(
                        onOpenKey = {},
                        onStartLueckentext = { started++ },
                    )
                }
            }

            onNodeWithTag(PRACTICE_LUECKENTEXT_TILE_TAG).performClick()

            assertEquals(1, started)
        }
}

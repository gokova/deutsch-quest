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
    fun settingsAction_isShown() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    PracticeScreen(
                        hasKey = true,
                        onOpenSettings = {},
                        onStartLueckentext = {},
                        onNoKeyTileTap = {},
                    )
                }
            }

            onNodeWithTag(PRACTICE_SETTINGS_ACTION_TAG).assertExists()
        }

    @Test
    fun tappingTheSettingsAction_opensSettings() =
        runComposeUiTest {
            var opened = 0
            setContent {
                DeutschQuestTheme {
                    PracticeScreen(
                        hasKey = true,
                        onOpenSettings = { opened++ },
                        onStartLueckentext = {},
                        onNoKeyTileTap = {},
                    )
                }
            }

            onNodeWithTag(PRACTICE_SETTINGS_ACTION_TAG).performClick()

            assertEquals(1, opened)
        }

    @Test
    fun lueckentextTile_isShown() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    PracticeScreen(
                        hasKey = true,
                        onOpenSettings = {},
                        onStartLueckentext = {},
                        onNoKeyTileTap = {},
                    )
                }
            }

            onNodeWithTag(PRACTICE_LUECKENTEXT_TILE_TAG).assertExists()
        }

    @Test
    fun tappingTheLueckentextTile_withAKey_startsASession() =
        runComposeUiTest {
            var started = 0
            setContent {
                DeutschQuestTheme {
                    PracticeScreen(
                        hasKey = true,
                        onOpenSettings = {},
                        onStartLueckentext = { started++ },
                        onNoKeyTileTap = {},
                    )
                }
            }

            onNodeWithTag(PRACTICE_LUECKENTEXT_TILE_TAG).performClick()

            assertEquals(1, started)
        }

    @Test
    fun tappingTheLueckentextTile_withNoKey_opensByokInstead() =
        runComposeUiTest {
            var started = 0
            var byokOpened = 0
            setContent {
                DeutschQuestTheme {
                    PracticeScreen(
                        hasKey = false,
                        onOpenSettings = {},
                        onStartLueckentext = { started++ },
                        onNoKeyTileTap = { byokOpened++ },
                    )
                }
            }

            onNodeWithTag(PRACTICE_LUECKENTEXT_TILE_TAG).performClick()

            assertEquals(0, started)
            assertEquals(1, byokOpened)
        }
}

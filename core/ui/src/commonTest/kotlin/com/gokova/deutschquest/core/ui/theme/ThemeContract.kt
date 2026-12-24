package com.gokova.deutschquest.core.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gokova.deutschquest.core.ui.component.ChoiceChip
import com.gokova.deutschquest.core.ui.component.GoIconButton
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
abstract class ThemeContract {
    @Test
    fun darkTheme_usesNightGymSurfaceAndLimeGoText() =
        runComposeUiTest {
            var surface = Color.Unspecified
            var primary = Color.Unspecified
            var go = Color.Unspecified
            setContent {
                DeutschQuestTheme(darkTheme = true) {
                    surface = MaterialTheme.colorScheme.surface
                    primary = MaterialTheme.colorScheme.primary
                    go = MaterialTheme.extendedColors.go
                }
            }

            assertEquals(Color(0xFF111214), surface)
            assertEquals(go, primary)
        }

    @Test
    fun lightTheme_turnsGoTextOliveButKeepsGoLime() =
        runComposeUiTest {
            var primary = Color.Unspecified
            var go = Color.Unspecified
            setContent {
                DeutschQuestTheme(darkTheme = false) {
                    primary = MaterialTheme.colorScheme.primary
                    go = MaterialTheme.extendedColors.go
                }
            }

            assertEquals(Color(0xFF4B5E00), primary)
            assertNotEquals(go, primary)
            assertEquals(Color(0xFFD4F23C), go)
        }

    @Test
    fun theme_exposesNightGymSpacing() =
        runComposeUiTest {
            var horizontal = Spacing().none
            setContent {
                DeutschQuestTheme { horizontal = MaterialTheme.spacing.screenHorizontal }
            }

            assertEquals(Spacing().screenHorizontal, horizontal)
        }

    @Test
    fun goIconButton_exposesContentDescription_clearsGlyphSemantics_andMeetsTouchTarget() =
        runComposeUiTest {
            var clicked = false
            setContent {
                DeutschQuestTheme {
                    GoIconButton(
                        glyph = "↑",
                        contentDescription = "Send",
                        onClick = { clicked = true },
                    )
                }
            }

            onNodeWithText("↑").assertDoesNotExist()
            onNodeWithContentDescription("Send")
                .assertWidthIsAtLeast(Spacing().minTouchTarget)
                .assertHeightIsAtLeast(Spacing().minTouchTarget)
                .performClick()
            assertTrue(clicked)
        }

    @Test
    fun choiceChip_exposesSelectedState_forTheActivePickOnly() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing().small)) {
                        ChoiceChip(
                            text = "EN",
                            selected = true,
                            onClick = {},
                            modifier = Modifier.testTag("selected_chip"),
                        )
                        ChoiceChip(
                            text = "DE",
                            selected = false,
                            onClick = {},
                            modifier = Modifier.testTag("unselected_chip"),
                        )
                    }
                }
            }

            onNodeWithTag("selected_chip").assertIsSelected()
            onNodeWithTag("unselected_chip").assertIsNotSelected()
        }

    @Test
    fun choiceChip_meetsMinTouchTarget_andReportsClicks() =
        runComposeUiTest {
            var clicked = false
            setContent {
                DeutschQuestTheme {
                    ChoiceChip(
                        text = "DE",
                        selected = false,
                        onClick = { clicked = true },
                    )
                }
            }

            onNodeWithText("DE")
                .assertWidthIsAtLeast(Spacing().minTouchTarget)
                .assertHeightIsAtLeast(Spacing().minTouchTarget)
                .performClick()
            assertTrue(clicked)
        }
}

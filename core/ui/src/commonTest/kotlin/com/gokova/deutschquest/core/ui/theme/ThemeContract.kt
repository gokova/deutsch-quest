package com.gokova.deutschquest.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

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
}

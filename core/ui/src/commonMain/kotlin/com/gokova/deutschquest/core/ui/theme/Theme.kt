package com.gokova.deutschquest.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember

/** Night gym theme. Dark is designed first; light is a full peer scheme. */
@Composable
fun DeutschQuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val colorScheme =
        remember(darkTheme) {
            if (darkTheme) colors.toDarkColorScheme() else colors.toLightColorScheme()
        }

    CompositionLocalProvider(
        LocalSpacing provides Spacing(),
        LocalExtendedColors provides colors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = deutschQuestTypography(),
            shapes = DeutschQuestShapes,
            content = content,
        )
    }
}

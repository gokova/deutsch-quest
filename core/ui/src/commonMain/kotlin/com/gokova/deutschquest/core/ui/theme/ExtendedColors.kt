package com.gokova.deutschquest.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalExtendedColors = staticCompositionLocalOf { DarkExtendedColors }

/** The Night gym tokens that have no Material 3 role, such as `correct` and `inkBody`. */
val MaterialTheme.extendedColors: DeutschQuestColors
    @Composable
    @ReadOnlyComposable
    get() = LocalExtendedColors.current

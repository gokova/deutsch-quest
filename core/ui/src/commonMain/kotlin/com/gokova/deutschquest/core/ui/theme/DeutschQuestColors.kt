package com.gokova.deutschquest.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Night gym colour tokens ([docs/DESIGN.md]). The scheme-specific values live in one place per
 * scheme; features read them through `MaterialTheme.extendedColors` or the Material 3 roles
 * and never write a raw colour.
 */
@Immutable
data class DeutschQuestColors(
    val surfaceBase: Color,
    val surfaceRaised: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color,
    val border: Color,
    val outline: Color,
    val inkPrimary: Color,
    val inkBody: Color,
    val inkSecondary: Color,
    val go: Color,
    val onGo: Color,
    val goText: Color,
    val correct: Color,
    val wrong: Color,
    val wrongTint: Color,
    val onWrongTint: Color,
)

private val Go = Color(0xFFD4F23C)
private val OnGo = Color(0xFF111214)
private val White = Color(0xFFFFFFFF)

internal val DarkExtendedColors =
    DeutschQuestColors(
        surfaceBase = Color(0xFF111214),
        surfaceRaised = Color(0xFF1C1E22),
        surfaceHigh = Color(0xFF26292E),
        surfaceHighest = Color(0xFF33363C),
        border = Color(0xFF33363C),
        outline = Color(0xFF44484F),
        inkPrimary = Color(0xFFF2F2F0),
        inkBody = Color(0xFFC9CCD1),
        inkSecondary = Color(0xFFA3A7AE),
        go = Go,
        onGo = OnGo,
        goText = Color(0xFFD4F23C),
        correct = Color(0xFF4ADE80),
        wrong = Color(0xFFFF8A7A),
        wrongTint = Color(0xFF3A2220),
        onWrongTint = Color(0xFFD9C3BF),
    )

internal val LightExtendedColors =
    DeutschQuestColors(
        surfaceBase = Color(0xFFF6F7F5),
        surfaceRaised = White,
        surfaceHigh = Color(0xFFECEEEA),
        surfaceHighest = Color(0xFFE1E5DC),
        border = Color(0xFFDADDE0),
        outline = Color(0xFFC4C8CC),
        inkPrimary = Color(0xFF15171A),
        inkBody = Color(0xFF3F444B),
        inkSecondary = Color(0xFF5B6068),
        go = Go,
        onGo = OnGo,
        goText = Color(0xFF4B5E00),
        correct = Color(0xFF1E7A46),
        wrong = Color(0xFFB42318),
        wrongTint = Color(0xFFFCE9E7),
        onWrongTint = Color(0xFF5A2A24),
    )

/** Material 3 role mapping from DESIGN.md. Roles the design does not name get neutral tones. */
internal fun DeutschQuestColors.toDarkColorScheme(): ColorScheme =
    darkColorScheme(
        primary = goText,
        onPrimary = onGo,
        primaryContainer = go,
        onPrimaryContainer = onGo,
        secondary = inkSecondary,
        onSecondary = surfaceBase,
        secondaryContainer = surfaceHigh,
        onSecondaryContainer = inkPrimary,
        tertiary = inkSecondary,
        onTertiary = surfaceBase,
        tertiaryContainer = surfaceHigh,
        onTertiaryContainer = inkPrimary,
        error = wrong,
        onError = surfaceBase,
        errorContainer = wrongTint,
        onErrorContainer = onWrongTint,
        background = surfaceBase,
        onBackground = inkPrimary,
        surface = surfaceBase,
        onSurface = inkPrimary,
        surfaceVariant = surfaceHigh,
        onSurfaceVariant = inkSecondary,
        surfaceContainerLowest = surfaceBase,
        surfaceContainerLow = surfaceBase,
        surfaceContainer = surfaceRaised,
        surfaceContainerHigh = surfaceHigh,
        surfaceContainerHighest = surfaceHighest,
        outline = outline,
        outlineVariant = border,
        inverseSurface = inkPrimary,
        inverseOnSurface = surfaceBase,
        inversePrimary = LightExtendedColors.goText,
        scrim = Color.Black,
    )

internal fun DeutschQuestColors.toLightColorScheme(): ColorScheme =
    lightColorScheme(
        primary = goText,
        onPrimary = White,
        primaryContainer = go,
        onPrimaryContainer = onGo,
        secondary = inkSecondary,
        onSecondary = White,
        secondaryContainer = surfaceHigh,
        onSecondaryContainer = inkPrimary,
        tertiary = inkSecondary,
        onTertiary = White,
        tertiaryContainer = surfaceHigh,
        onTertiaryContainer = inkPrimary,
        error = wrong,
        onError = White,
        errorContainer = wrongTint,
        onErrorContainer = onWrongTint,
        background = surfaceBase,
        onBackground = inkPrimary,
        surface = surfaceBase,
        onSurface = inkPrimary,
        surfaceVariant = surfaceHigh,
        onSurfaceVariant = inkSecondary,
        surfaceContainerLowest = surfaceBase,
        surfaceContainerLow = surfaceBase,
        surfaceContainer = surfaceRaised,
        surfaceContainerHigh = surfaceHigh,
        surfaceContainerHighest = surfaceHighest,
        outline = outline,
        outlineVariant = border,
        inverseSurface = inkPrimary,
        inverseOnSurface = surfaceBase,
        inversePrimary = DarkExtendedColors.goText,
        scrim = Color.Black,
    )

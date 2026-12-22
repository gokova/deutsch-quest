package com.gokova.deutschquest.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.gokova.deutschquest.core.ui.generated.resources.Res
import com.gokova.deutschquest.core.ui.generated.resources.inter_regular
import com.gokova.deutschquest.core.ui.generated.resources.inter_semi_bold
import com.gokova.deutschquest.core.ui.generated.resources.space_grotesk_bold
import org.jetbrains.compose.resources.Font

/**
 * The Night gym type scale, mapped onto Material 3 slots:
 * display is `headlineLarge`, headline is `headlineMedium`, title is `titleMedium`,
 * reading is `bodyLarge`, body is `bodyMedium`, body-small is `bodySmall`, button is
 * `labelLarge`, meta is `labelMedium` and section-label is `labelSmall`.
 * Space Grotesk carries the headings and buttons; Inter carries everything you read.
 */
@Composable
fun deutschQuestTypography(): Typography {
    val grotesk = FontFamily(Font(Res.font.space_grotesk_bold, FontWeight.Bold))
    val inter =
        FontFamily(
            Font(Res.font.inter_regular, FontWeight.Normal),
            Font(Res.font.inter_semi_bold, FontWeight.SemiBold),
        )
    return remember(grotesk, inter) { typographyFor(grotesk, inter) }
}

internal fun typographyFor(
    grotesk: FontFamily,
    inter: FontFamily,
): Typography {
    val display = style(grotesk, FontWeight.Bold, 30.sp, 36.sp)
    val headline = style(grotesk, FontWeight.Bold, 20.sp, 26.sp)
    val title = style(grotesk, FontWeight.Bold, 16.sp, 22.sp)
    val body = style(inter, FontWeight.Normal, 15.sp, 22.sp)
    return Typography(
        displayLarge = display,
        displayMedium = display,
        displaySmall = display,
        headlineLarge = display,
        headlineMedium = headline,
        headlineSmall = headline,
        titleLarge = headline,
        titleMedium = title,
        titleSmall = title,
        bodyLarge = style(inter, FontWeight.Normal, 16.sp, 26.sp),
        bodyMedium = body,
        bodySmall = style(inter, FontWeight.Normal, 13.sp, 19.sp),
        labelLarge = style(grotesk, FontWeight.Bold, 14.sp, 18.sp),
        labelMedium = style(inter, FontWeight.Normal, 12.sp, 16.sp),
        labelSmall = style(inter, FontWeight.SemiBold, 11.sp, 14.sp, 0.1.em),
    )
}

private fun style(
    family: FontFamily,
    weight: FontWeight,
    size: TextUnit,
    lineHeight: TextUnit,
    letterSpacing: TextUnit = TextUnit.Unspecified,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
)

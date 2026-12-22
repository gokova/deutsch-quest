package com.gokova.deutschquest.core.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import kotlin.test.Test
import kotlin.test.assertEquals

class TypographyTest {
    @Test
    fun typographyFor_usesGroteskForHeadingsAndInterForBody() {
        val grotesk = FontFamily.Serif
        val inter = FontFamily.SansSerif

        val typography = typographyFor(grotesk, inter)

        assertEquals(grotesk, typography.headlineMedium.fontFamily)
        assertEquals(FontWeight.Bold, typography.headlineMedium.fontWeight)
        assertEquals(inter, typography.bodyMedium.fontFamily)
        assertEquals(FontWeight.Normal, typography.bodyMedium.fontWeight)
    }
}

package com.gokova.deutschquest.core.ui.theme

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SpacingTest {
    @Test
    fun defaultSpacing_hasExpectedTokens() {
        val spacing = Spacing()
        assertEquals(0.dp, spacing.none)
        assertEquals(16.dp, spacing.medium)
        assertEquals(24.dp, spacing.large)
        assertTrue(spacing.medium < spacing.large)
    }
}

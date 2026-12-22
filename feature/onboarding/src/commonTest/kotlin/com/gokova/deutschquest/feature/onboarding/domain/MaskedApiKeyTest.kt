package com.gokova.deutschquest.feature.onboarding.domain

import com.gokova.deutschquest.feature.onboarding.domain.model.MaskedApiKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class MaskedApiKeyTest {
    @Test
    fun longKey_showsBulletsAndLastFour() {
        val masked = MaskedApiKey.of("AIzaSyExampleKey-abc123")

        assertEquals("••••••••c123", masked.display)
        assertFalse(masked.display.contains("AIza"))
    }

    @Test
    fun shortKey_showsOnlyBullets() {
        assertEquals("••••••••", MaskedApiKey.of("short-key").display)
    }
}

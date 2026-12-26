package com.gokova.deutschquest.core.ai.gemini

import kotlin.test.Test
import kotlin.test.assertEquals

class GapMarkersTest {
    private val ids = setOf("1", "2")

    @Test
    fun everyGapStyle_becomesTheSameMarker() {
        val expected = "Ich (1)\u00A0________ und (2)\u00A0________."

        listOf(
            "Ich (1) und [2].",
            "Ich [1] ___ und (2)___.",
            "Ich ___ (1) und ___(2)___.",
            "Ich (1) ... und [ 2 ] ….",
            expected,
        ).forEach { assertEquals(expected, it.withUniformGaps(ids), it) }
    }

    @Test
    fun aGapGluedToAWord_getsASpace() {
        assertEquals("(1)\u00A0________ ich", "(1)ich".withUniformGaps(ids))
    }

    @Test
    fun numbersThatAreNotItems_areLeftAlone() {
        val text = "Seit (2024) hier [3]."

        assertEquals(text, text.withUniformGaps(ids))
    }

    @Test
    fun aMatchingNumberAfterTheGap_staysAsWritten() {
        assertEquals(
            "Ich (1)\u00A0________.\nnehmen (1)",
            "Ich (1).\nnehmen (1)".withUniformGaps(ids),
        )
    }
}

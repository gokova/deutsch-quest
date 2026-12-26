package com.gokova.deutschquest.feature.practice.domain

import com.gokova.deutschquest.core.model.Level
import kotlin.test.Test
import kotlin.test.assertEquals

class LevelSelectionTest {
    @Test
    fun aNeighbour_joins_andANonNeighbour_startsOver() {
        assertEquals(listOf(Level.A2, Level.B1), listOf(Level.A2).toggled(Level.B1))
        assertEquals(listOf(Level.A1), listOf(Level.A2, Level.B1).toggled(Level.A1))
        assertEquals(listOf(Level.A1, Level.A2), listOf(Level.A2).toggled(Level.A1))
        assertEquals(listOf(Level.B2), listOf(Level.A1).toggled(Level.B2))
    }

    @Test
    fun tappingASelectedLevel_dropsItOnlyWhenAnotherStays() {
        assertEquals(listOf(Level.B1), listOf(Level.A2, Level.B1).toggled(Level.A2))
        assertEquals(listOf(Level.A2), listOf(Level.A2).toggled(Level.A2))
    }
}

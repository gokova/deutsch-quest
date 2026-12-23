package com.gokova.deutschquest.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EnumCodesTest {
    @Test
    fun level_fromCode_roundTripsEveryEntry() {
        Level.entries.forEach { assertEquals(it, Level.fromCode(it.code)) }
    }

    @Test
    fun level_fromCode_isNullForAnUnknownCode() {
        assertNull(Level.fromCode("C1"))
    }

    @Test
    fun mistakeCategory_hasExactlySixteenEntries() {
        assertEquals(16, MistakeCategory.entries.size)
    }

    @Test
    fun mistakeCategory_fromCode_roundTripsEveryEntry() {
        MistakeCategory.entries.forEach { assertEquals(it, MistakeCategory.fromCode(it.code)) }
    }

    @Test
    fun wordClass_fromCode_roundTripsEveryEntry() {
        WordClass.entries.forEach { assertEquals(it, WordClass.fromCode(it.code)) }
    }

    @Test
    fun exerciseType_fromCode_roundTripsEveryEntry() {
        ExerciseType.entries.forEach { assertEquals(it, ExerciseType.fromCode(it.code)) }
    }

    @Test
    fun tutorLanguage_fromCode_roundTripsEveryEntry() {
        TutorLanguage.entries.forEach { assertEquals(it, TutorLanguage.fromCode(it.code)) }
    }
}

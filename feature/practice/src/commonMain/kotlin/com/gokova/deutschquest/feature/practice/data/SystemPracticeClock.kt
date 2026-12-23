package com.gokova.deutschquest.feature.practice.data

import com.gokova.deutschquest.feature.practice.domain.PracticeClock
import kotlin.time.Clock

/** The system's own notion of "now", kept out of the pure domain layer. */
class SystemPracticeClock : PracticeClock {
    override fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()
}

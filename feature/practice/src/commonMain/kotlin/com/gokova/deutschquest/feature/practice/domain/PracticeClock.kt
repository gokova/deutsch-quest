package com.gokova.deutschquest.feature.practice.domain

/** UTC epoch milliseconds, for the Session row's AD-14 timestamps. */
interface PracticeClock {
    fun nowMillis(): Long
}

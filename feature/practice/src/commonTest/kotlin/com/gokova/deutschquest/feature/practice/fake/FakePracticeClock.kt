package com.gokova.deutschquest.feature.practice.fake

import com.gokova.deutschquest.feature.practice.domain.PracticeClock

class FakePracticeClock : PracticeClock {
    override fun nowMillis(): Long = 0L
}

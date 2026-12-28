package com.gokova.deutschquest.feature.practice.domain

import com.gokova.deutschquest.feature.practice.domain.model.AppOpen
import com.gokova.deutschquest.feature.practice.domain.model.OpenKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AppOpenTrackerTest {
    private var now = 100L
    private val tracker =
        AppOpenTracker(
            object : PracticeClock {
                override fun nowMillis() = now
            },
        )

    @Test
    fun theFirstOpen_isColdFromCreation_andTakenOnce() {
        tracker.onForeground()
        assertEquals(AppOpen(OpenKind.COLD, 100), tracker.pending)

        tracker.enter(1L)

        assertNull(tracker.pending)
    }

    @Test
    fun aReturnFromTheBackground_isAWarmOpenAtTheReturnTime() {
        tracker.enter(1L)
        tracker.exit(1L)
        tracker.onBackground()
        now = 500

        tracker.onForeground()

        assertEquals(AppOpen(OpenKind.WARM, 500), tracker.pending)
    }

    @Test
    fun aReturnWhileASessionIsOnScreen_leavesNothingPending() {
        tracker.enter(1L)
        tracker.onBackground()

        tracker.onForeground()

        assertNull(tracker.pending)
    }
}

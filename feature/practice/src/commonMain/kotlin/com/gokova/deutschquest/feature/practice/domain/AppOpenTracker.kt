package com.gokova.deutschquest.feature.practice.domain

import com.gokova.deutschquest.feature.practice.domain.model.AppOpen
import com.gokova.deutschquest.feature.practice.domain.model.OpenKind

/**
 * Holds the latest app open until a session screen takes it. Created with the process, so its first
 * open is the cold one. Used from the main thread only.
 */
class AppOpenTracker(private val clock: PracticeClock) {
    var pending: AppOpen? = openNow(OpenKind.COLD)
        private set

    private var inBackground = false
    private val sessionsOnScreen = mutableSetOf<Long>()

    fun onBackground() {
        inBackground = true
    }

    fun onForeground() {
        if (!inBackground) return
        inBackground = false
        // A return to a session screen is that session's own, so no later one may claim it.
        if (sessionsOnScreen.isEmpty()) pending = openNow(OpenKind.WARM)
    }

    /** [sessionId] is on a screen now, so the pending open is used up. */
    fun enter(sessionId: Long) {
        sessionsOnScreen += sessionId
        pending = null
    }

    /** The screen of [sessionId] is gone. */
    fun exit(sessionId: Long) {
        sessionsOnScreen -= sessionId
    }

    private fun openNow(kind: OpenKind) = AppOpen(kind, clock.nowMillis())
}

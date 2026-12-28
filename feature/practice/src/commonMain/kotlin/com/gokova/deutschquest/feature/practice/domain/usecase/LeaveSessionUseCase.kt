package com.gokova.deutschquest.feature.practice.domain.usecase

import com.gokova.deutschquest.feature.practice.domain.AppOpenTracker
import com.gokova.deutschquest.feature.practice.domain.PracticeClock
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * E01-REQ-38: marks the session Left when its screen is gone. It runs in [scope], which outlives
 * the screen.
 */
class LeaveSessionUseCase(
    private val sessionRepository: SessionRepository,
    private val clock: PracticeClock,
    private val scope: CoroutineScope,
    private val appOpenTracker: AppOpenTracker,
) {
    private var pendingLeave: Job? = null

    operator fun invoke(sessionId: Long) {
        appOpenTracker.exit(sessionId)
        val previous = pendingLeave
        pendingLeave =
            scope.launch {
                previous?.join()
                try {
                    sessionRepository.leaveSession(sessionId, clock.nowMillis())
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    // The next start marks it Left anyway (INV-16).
                }
            }
    }

    /** Waits for any queued leave to finish before a new session queries active rows. */
    suspend fun awaitPending() {
        pendingLeave?.join()
    }
}

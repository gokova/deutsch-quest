package com.gokova.deutschquest.feature.practice.domain.usecase

import kotlin.coroutines.cancellation.CancellationException
import com.gokova.deutschquest.feature.practice.domain.model.SessionSnapshot
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository

/** Reads the session as it stands now, for the ViewModel to render. */
class GetSessionSnapshotUseCase(
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(sessionId: Long): SessionSnapshot? =
        sessionRepository.getSnapshot(sessionId)
}

/** The stored session, or null when it cannot be read. */
internal suspend fun GetSessionSnapshotUseCase.orNull(sessionId: Long): SessionSnapshot? =
    try {
        this(sessionId)
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        null
    }

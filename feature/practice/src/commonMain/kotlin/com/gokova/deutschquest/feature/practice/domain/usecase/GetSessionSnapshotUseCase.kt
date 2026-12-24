package com.gokova.deutschquest.feature.practice.domain.usecase

import com.gokova.deutschquest.feature.practice.domain.model.SessionSnapshot
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository

/** Reads the session as it stands now, for the ViewModel to render. */
class GetSessionSnapshotUseCase(
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(sessionId: Long): SessionSnapshot? =
        sessionRepository.getSnapshot(sessionId)
}

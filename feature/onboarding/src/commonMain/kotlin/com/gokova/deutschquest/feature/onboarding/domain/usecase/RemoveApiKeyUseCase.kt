package com.gokova.deutschquest.feature.onboarding.domain.usecase

import com.gokova.deutschquest.feature.onboarding.domain.repository.ApiKeyRepository

/** Removes the stored key (Settings' Remove row, after the confirm dialog). */
class RemoveApiKeyUseCase(
    private val repository: ApiKeyRepository,
) {
    suspend operator fun invoke() = repository.remove()
}

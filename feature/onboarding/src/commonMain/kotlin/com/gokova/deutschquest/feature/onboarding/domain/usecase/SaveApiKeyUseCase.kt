package com.gokova.deutschquest.feature.onboarding.domain.usecase

import com.gokova.deutschquest.feature.onboarding.domain.repository.ApiKeyRepository

class SaveApiKeyUseCase(
    private val repository: ApiKeyRepository,
) {
    /** Saves the trimmed [key]. A blank key is ignored, so the stored key is never emptied. */
    suspend operator fun invoke(key: String) {
        val trimmed = key.trim()
        if (trimmed.isNotEmpty()) repository.save(trimmed)
    }
}

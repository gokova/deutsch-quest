package com.gokova.deutschquest.feature.onboarding.domain.usecase

import com.gokova.deutschquest.feature.onboarding.domain.model.MaskedApiKey
import com.gokova.deutschquest.feature.onboarding.domain.repository.ApiKeyRepository
import kotlinx.coroutines.flow.Flow

class ObserveMaskedApiKeyUseCase(
    private val repository: ApiKeyRepository,
) {
    operator fun invoke(): Flow<MaskedApiKey?> = repository.observeMasked()
}

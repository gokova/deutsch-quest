package com.gokova.deutschquest.feature.onboarding.domain.usecase

import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

/** Whether onboarding has already been completed (decides the app's start destination). */
class ObserveOnboardingDoneUseCase(
    private val repository: SettingsRepository,
) {
    operator fun invoke(): Flow<Boolean> = repository.observeOnboardingDone()
}

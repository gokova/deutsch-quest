package com.gokova.deutschquest.feature.onboarding.domain.usecase

import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository

/** Marks onboarding as finished, so the app opens straight to Practice next launch. */
class SetOnboardingDoneUseCase(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(done: Boolean) = repository.setOnboardingDone(done)
}

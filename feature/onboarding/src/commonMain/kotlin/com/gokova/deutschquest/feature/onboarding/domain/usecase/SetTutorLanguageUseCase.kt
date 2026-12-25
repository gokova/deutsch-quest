package com.gokova.deutschquest.feature.onboarding.domain.usecase

import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository

/** Stores the tutor-language preset chosen on onboarding step 1 or Settings. */
class SetTutorLanguageUseCase(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(language: AppLanguage) = repository.setTutorLanguage(language)
}

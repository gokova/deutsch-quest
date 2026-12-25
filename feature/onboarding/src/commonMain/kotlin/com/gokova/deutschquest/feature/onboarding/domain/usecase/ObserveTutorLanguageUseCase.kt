package com.gokova.deutschquest.feature.onboarding.domain.usecase

import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

/** The tutor-language preset, shared by onboarding step 1 and Settings' tutor-language row. */
class ObserveTutorLanguageUseCase(
    private val repository: SettingsRepository,
) {
    operator fun invoke(): Flow<AppLanguage> = repository.observeTutorLanguage()
}

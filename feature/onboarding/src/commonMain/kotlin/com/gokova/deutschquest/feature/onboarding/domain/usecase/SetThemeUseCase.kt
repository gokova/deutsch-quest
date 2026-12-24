package com.gokova.deutschquest.feature.onboarding.domain.usecase

import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository

/** Stores the theme preference chosen on Settings' theme row. */
class SetThemeUseCase(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(preference: ThemePreference) = repository.setTheme(preference)
}

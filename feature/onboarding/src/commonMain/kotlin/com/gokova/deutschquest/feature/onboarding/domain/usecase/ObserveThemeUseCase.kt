package com.gokova.deutschquest.feature.onboarding.domain.usecase

import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

/** The stored theme preference, so `App()` can follow a change made in Settings. */
class ObserveThemeUseCase(
    private val repository: SettingsRepository,
) {
    operator fun invoke(): Flow<ThemePreference> = repository.observeTheme()
}

package com.gokova.deutschquest.feature.onboarding.fake

import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSettingsRepository(
    onboardingDone: Boolean = false,
    theme: ThemePreference = ThemePreference.SYSTEM,
    tutorLanguage: AppLanguage = AppLanguage.ENGLISH,
) : SettingsRepository {
    private val onboardingDoneFlow = MutableStateFlow(onboardingDone)
    private val themeFlow = MutableStateFlow(theme)
    private val tutorLanguageFlow = MutableStateFlow(tutorLanguage)

    override fun observeOnboardingDone(): Flow<Boolean> = onboardingDoneFlow

    override suspend fun setOnboardingDone(done: Boolean) {
        onboardingDoneFlow.value = done
    }

    override fun observeTheme(): Flow<ThemePreference> = themeFlow

    override suspend fun setTheme(preference: ThemePreference) {
        themeFlow.value = preference
    }

    override fun observeTutorLanguage(): Flow<AppLanguage> = tutorLanguageFlow

    override suspend fun setTutorLanguage(language: AppLanguage) {
        tutorLanguageFlow.value = language
    }
}

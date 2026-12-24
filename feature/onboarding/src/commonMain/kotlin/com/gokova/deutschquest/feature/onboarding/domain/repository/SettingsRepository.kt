package com.gokova.deutschquest.feature.onboarding.domain.repository

import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import kotlinx.coroutines.flow.Flow

/**
 * The small set of app-wide preferences owned by onboarding: whether onboarding has been
 * finished, the theme choice and the tutor's language. One small store, not three (they are
 * small, co-located, and all owned by `:feature:onboarding`).
 */
interface SettingsRepository {
    /** Emits whether onboarding has been finished. False until [setOnboardingDone] is called. */
    fun observeOnboardingDone(): Flow<Boolean>

    suspend fun setOnboardingDone(done: Boolean)

    /** Emits the stored theme choice, [ThemePreference.SYSTEM] until changed. */
    fun observeTheme(): Flow<ThemePreference>

    suspend fun setTheme(preference: ThemePreference)

    /** Emits the stored tutor language, [AppLanguage.ENGLISH] until changed. */
    fun observeTutorLanguage(): Flow<AppLanguage>

    suspend fun setTutorLanguage(language: AppLanguage)
}

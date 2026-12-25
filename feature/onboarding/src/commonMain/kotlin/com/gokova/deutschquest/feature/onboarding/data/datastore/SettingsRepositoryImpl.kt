package com.gokova.deutschquest.feature.onboarding.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retry
import okio.IOException

/** DataStore Preferences-backed [SettingsRepository]. An unreadable (e.g. corrupted) store
 * degrades to each setting's default, the same "unreadable counts as missing" rule
 * [com.gokova.deutschquest.feature.onboarding.data.repository.ApiKeyRepositoryImpl] already
 * applies to the stored key. */
internal class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {
    override fun observeOnboardingDone(): Flow<Boolean> =
        dataStore.data
            .retryTransientIo()
            .map { it[ONBOARDING_DONE_KEY] ?: false }
            .recoverToDefault(false)

    override suspend fun setOnboardingDone(done: Boolean) {
        dataStore.edit { it[ONBOARDING_DONE_KEY] = done }
    }

    override fun observeTheme(): Flow<ThemePreference> =
        dataStore.data
            .retryTransientIo()
            .map { prefs ->
                prefs[THEME_KEY]
                    ?.let { stored -> ThemePreference.entries.find { it.name == stored } }
                    ?: ThemePreference.SYSTEM
            }.recoverToDefault(ThemePreference.SYSTEM)

    override suspend fun setTheme(preference: ThemePreference) {
        dataStore.edit { it[THEME_KEY] = preference.name }
    }

    override fun observeTutorLanguage(): Flow<AppLanguage> =
        dataStore.data
            .retryTransientIo()
            .map { prefs ->
                prefs[TUTOR_LANGUAGE_KEY]
                    ?.let { stored -> AppLanguage.entries.find { it.name == stored } }
                    ?: AppLanguage.ENGLISH
            }.recoverToDefault(AppLanguage.ENGLISH)

    override suspend fun setTutorLanguage(language: AppLanguage) {
        dataStore.edit { it[TUTOR_LANGUAGE_KEY] = language.name }
    }

    private fun Flow<Preferences>.retryTransientIo(): Flow<Preferences> =
        retry(1) { it is IOException }

    /** An unreadable DataStore counts as "use the default", same rationale as
     * [com.gokova.deutschquest.feature.onboarding.data.repository.ApiKeyRepositoryImpl]. */
    private fun <T> Flow<T>.recoverToDefault(default: T): Flow<T> =
        catch { thrown ->
            if (thrown is CancellationException) throw thrown
            emit(default)
        }

    private companion object {
        val ONBOARDING_DONE_KEY = booleanPreferencesKey("onboarding_done")
        val THEME_KEY = stringPreferencesKey("theme_preference")
        val TUTOR_LANGUAGE_KEY = stringPreferencesKey("tutor_language")
    }
}

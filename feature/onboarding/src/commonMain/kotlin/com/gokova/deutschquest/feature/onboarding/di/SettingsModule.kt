package com.gokova.deutschquest.feature.onboarding.di

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.gokova.deutschquest.feature.onboarding.data.datastore.SettingsRepositoryImpl
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import okio.Path
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.core.scope.Scope
import org.koin.dsl.onClose

internal const val SETTINGS_DATASTORE_FILE_NAME = "settings.preferences_pb"
private val settingsDataStoreScopeQualifier = named("settingsDataStoreScope")

internal fun settingsCorruptionHandler(): ReplaceFileCorruptionHandler<Preferences> =
    ReplaceFileCorruptionHandler { emptyPreferences() }

internal fun Module.bindSettingsDataStore(producePath: Scope.() -> Path) {
    single(settingsDataStoreScopeQualifier) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO)
    } onClose { scope ->
        scope?.cancel()
    }
    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.createWithPath(
            corruptionHandler = settingsCorruptionHandler(),
            scope = get(settingsDataStoreScopeQualifier),
            produceFile = { producePath() },
        )
    }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
}

/**
 * Koin module that provides the platform's DataStore-backed
 * [com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository]. Loaded
 * only by the app (see `appModules`), never by [onboardingFeatureModule] itself, so tests can
 * swap in a fake the same way they swap [com.gokova.deutschquest.core.security.ApiKeyStore].
 */
expect val settingsDataStoreModule: Module

package com.gokova.deutschquest.feature.onboarding.data.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.gokova.deutschquest.feature.onboarding.di.settingsCorruptionHandler
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.IOException
import okio.Path
import okio.Path.Companion.toPath
import okio.SYSTEM
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Exercises the real DataStore round-trip and the fallback-to-default behavior that
 * [SettingsRepositoryImpl] relies on, since every consumer only ever sees it through fakes. */
class SettingsRepositoryImplTest {
    private val tempPath: Path =
        (FileSystem.SYSTEM_TEMPORARY_DIRECTORY.toString() +
            "/settings-repository-impl-test-${Random.nextLong()}.preferences_pb").toPath()
    private val scopes = mutableListOf<CoroutineScope>()

    @AfterTest
    fun cleanUp() {
        scopes.forEach { it.cancel() }
        FileSystem.SYSTEM.delete(tempPath, mustExist = false)
    }

    private fun newDataStore(): DataStore<Preferences> {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scopes += scope
        return PreferenceDataStoreFactory.createWithPath(
            corruptionHandler = settingsCorruptionHandler(),
            scope = scope,
        ) { tempPath }
    }

    private fun newRepository() = SettingsRepositoryImpl(newDataStore())

    @Test
    fun onboardingDone_defaultsToFalse_andRoundTrips() =
        runTest {
            val repository = newRepository()
            assertFalse(repository.observeOnboardingDone().first())

            repository.setOnboardingDone(true)

            assertTrue(repository.observeOnboardingDone().first())
        }

    @Test
    fun theme_defaultsToSystem_andRoundTrips() =
        runTest {
            val repository = newRepository()
            assertEquals(ThemePreference.SYSTEM, repository.observeTheme().first())

            repository.setTheme(ThemePreference.DARK)

            assertEquals(ThemePreference.DARK, repository.observeTheme().first())
        }

    @Test
    fun theme_fallsBackToSystem_whenStoredValueIsNotARecognizedName() =
        runTest {
            val dataStore = newDataStore()
            dataStore.edit { it[stringPreferencesKey("theme_preference")] = "not_a_real_value" }
            val repository = SettingsRepositoryImpl(dataStore)

            assertEquals(ThemePreference.SYSTEM, repository.observeTheme().first())
        }

    @Test
    fun tutorLanguage_defaultsToEnglish_andRoundTrips() =
        runTest {
            val repository = newRepository()
            assertEquals(AppLanguage.ENGLISH, repository.observeTutorLanguage().first())

            repository.setTutorLanguage(AppLanguage.TURKISH)

            assertEquals(AppLanguage.TURKISH, repository.observeTutorLanguage().first())
        }

    @Test
    fun tutorLanguage_fallsBackToEnglish_whenStoredValueIsNotARecognizedName() =
        runTest {
            val dataStore = newDataStore()
            dataStore.edit { it[stringPreferencesKey("tutor_language")] = "not_a_real_value" }
            val repository = SettingsRepositoryImpl(dataStore)

            assertEquals(AppLanguage.ENGLISH, repository.observeTutorLanguage().first())
        }

    @Test
    fun corruptionHandler_replacesCorruptStoreWithEmptyPreferences() =
        runTest {
            val replacement =
                settingsCorruptionHandler().handleCorruption(CorruptionException("bad proto"))

            assertEquals(emptyPreferences(), replacement)
        }

    @Test
    fun unreadableDataStoreFlow_recoversToDefaults() =
        runTest {
            val corruptStore =
                object : DataStore<Preferences> {
                    override val data: Flow<Preferences> =
                        flow { throw CorruptionException("bad proto") }

                    override suspend fun updateData(
                        transform: suspend (t: Preferences) -> Preferences,
                    ): Preferences = emptyPreferences()
                }
            val repository = SettingsRepositoryImpl(corruptStore)

            assertFalse(repository.observeOnboardingDone().first())
            assertEquals(ThemePreference.SYSTEM, repository.observeTheme().first())
            assertEquals(AppLanguage.ENGLISH, repository.observeTutorLanguage().first())
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun transientIoFailure_retriesAndKeepsObservingUpdates() =
        runTest(UnconfinedTestDispatcher()) {
            val upstream = MutableSharedFlow<Preferences>()
            var attempt = 0
            val flakyStore =
                object : DataStore<Preferences> {
                    override val data: Flow<Preferences> =
                        flow {
                            if (attempt++ == 0) throw IOException("transient read error")
                            upstream.collect { emit(it) }
                        }

                    override suspend fun updateData(
                        transform: suspend (t: Preferences) -> Preferences,
                    ): Preferences = emptyPreferences()
                }
            val repository = SettingsRepositoryImpl(flakyStore)
            val seen = mutableListOf<ThemePreference>()
            val job = launch { repository.observeTheme().take(2).toList(seen) }

            upstream.emit(emptyPreferences())
            val next = emptyPreferences().toMutablePreferences()
            next[stringPreferencesKey("theme_preference")] = ThemePreference.LIGHT.name
            upstream.emit(next)
            job.join()

            assertEquals(listOf(ThemePreference.SYSTEM, ThemePreference.LIGHT), seen)
        }

    @Test
    fun unreadableDataStoreFlow_propagatesCancellationException() =
        runTest {
            val cancellingStore =
                object : DataStore<Preferences> {
                    override val data: Flow<Preferences> =
                        flow { throw CancellationException("cancelled") }

                    override suspend fun updateData(
                        transform: suspend (t: Preferences) -> Preferences,
                    ): Preferences = emptyPreferences()
                }
            val repository = SettingsRepositoryImpl(cancellingStore)

            assertFailsWith<CancellationException> { repository.observeOnboardingDone().first() }
            assertFailsWith<CancellationException> { repository.observeTheme().first() }
            assertFailsWith<CancellationException> { repository.observeTutorLanguage().first() }
        }
}

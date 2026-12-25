package com.gokova.deutschquest.feature.onboarding.di

import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.koinApplication
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class AndroidSettingsModuleTest {
    private val settingsFile: File
        get() = File(RuntimeEnvironment.getApplication().filesDir, SETTINGS_DATASTORE_FILE_NAME)

    @Before
    @After
    fun deleteSettingsFile() {
        settingsFile.delete()
    }

    @Test
    fun settingsDataStoreModule_persistsPreferencesAcrossKoinRestarts() =
        runTest {
            val firstApp =
                koinApplication {
                    androidContext(RuntimeEnvironment.getApplication())
                    modules(settingsDataStoreModule)
                }
            try {
                val firstRepo = firstApp.koin.get<SettingsRepository>()
                firstRepo.setOnboardingDone(true)
                firstRepo.setTheme(ThemePreference.DARK)
                firstRepo.setTutorLanguage(AppLanguage.TURKISH)
            } finally {
                firstApp.close()
            }

            val secondApp =
                koinApplication {
                    androidContext(RuntimeEnvironment.getApplication())
                    modules(settingsDataStoreModule)
                }
            try {
                val secondRepo = secondApp.koin.get<SettingsRepository>()
                assertTrue(secondRepo.observeOnboardingDone().first())
                assertEquals(ThemePreference.DARK, secondRepo.observeTheme().first())
                assertEquals(AppLanguage.TURKISH, secondRepo.observeTutorLanguage().first())
            } finally {
                secondApp.close()
            }
        }

    @Test
    fun settingsDataStoreModule_corruptOnDiskFile_recoversToDefaultsAndAcceptsNewWrites() =
        runTest {
            settingsFile.parentFile?.mkdirs()
            settingsFile.writeText("not-a-valid-protobuf-payload")
            val app =
                koinApplication {
                    androidContext(RuntimeEnvironment.getApplication())
                    modules(settingsDataStoreModule)
                }
            try {
                val repository = app.koin.get<SettingsRepository>()
                assertFalse(repository.observeOnboardingDone().first())
                assertEquals(ThemePreference.SYSTEM, repository.observeTheme().first())
                assertEquals(AppLanguage.ENGLISH, repository.observeTutorLanguage().first())

                repository.setTheme(ThemePreference.DARK)
                assertEquals(ThemePreference.DARK, repository.observeTheme().first())
            } finally {
                app.close()
            }
        }
}

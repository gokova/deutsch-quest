@file:OptIn(ExperimentalForeignApi::class)

package com.gokova.deutschquest.feature.onboarding.di

import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.koin.dsl.koinApplication
import platform.Foundation.NSFileManager
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IosSettingsModuleTest {
    @BeforeTest
    @AfterTest
    fun deleteSettingsFile() {
        NSFileManager.defaultManager.removeItemAtPath(settingsDataStorePath(), error = null)
    }

    @Test
    fun settingsDataStoreModule_persistsPreferencesAcrossKoinRestarts() =
        runTest {
            val firstApp = koinApplication { modules(settingsDataStoreModule) }
            try {
                val firstRepo = firstApp.koin.get<SettingsRepository>()
                firstRepo.setOnboardingDone(true)
                firstRepo.setTheme(ThemePreference.DARK)
                firstRepo.setTutorLanguage(AppLanguage.TURKISH)
            } finally {
                firstApp.close()
            }

            val secondApp = koinApplication { modules(settingsDataStoreModule) }
            try {
                val secondRepo = secondApp.koin.get<SettingsRepository>()
                assertTrue(secondRepo.observeOnboardingDone().first())
                assertEquals(ThemePreference.DARK, secondRepo.observeTheme().first())
                assertEquals(AppLanguage.TURKISH, secondRepo.observeTutorLanguage().first())
            } finally {
                secondApp.close()
            }
        }
}

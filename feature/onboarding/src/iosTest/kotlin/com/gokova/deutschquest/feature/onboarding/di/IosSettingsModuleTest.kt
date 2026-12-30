@file:OptIn(ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package com.gokova.deutschquest.feature.onboarding.di

import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.koin.dsl.koinApplication
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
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

    @Test
    fun dataFile_sitsInApplicationSupport() {
        assertTrue("/Library/Application Support/private/" in settingsDataStorePath())
    }

    @Test
    fun dataFolder_isExcludedFromBackup() =
        memScoped {
            val path = settingsDataStorePath().substringBeforeLast('/')
            val folder = NSURL.fileURLWithPath(path, isDirectory = true)
            val excluded = alloc<ObjCObjectVar<Any?>>()

            folder.getResourceValue(excluded.ptr, NSURLIsExcludedFromBackupKey, null)

            assertEquals(true, excluded.value as? Boolean)
        }
}

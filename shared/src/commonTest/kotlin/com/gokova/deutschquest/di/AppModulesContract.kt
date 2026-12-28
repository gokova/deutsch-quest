package com.gokova.deutschquest.di

import androidx.lifecycle.SavedStateHandle
import com.gokova.deutschquest.ThemeViewModel
import com.gokova.deutschquest.core.database.AppDatabase
import com.gokova.deutschquest.feature.onboarding.presentation.ApiKeyViewModel
import com.gokova.deutschquest.feature.onboarding.presentation.OnboardingDoneViewModel
import com.gokova.deutschquest.feature.onboarding.presentation.OnboardingLanguagesViewModel
import com.gokova.deutschquest.feature.onboarding.presentation.SettingsViewModel
import com.gokova.deutschquest.feature.practice.presentation.SessionViewModel
import com.gokova.deutschquest.feature.practice.presentation.SetupViewModel
import com.gokova.deutschquest.navigation.PracticeGateViewModel
import com.gokova.deutschquest.navigation.StartViewModel
import org.koin.core.KoinApplication
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertNotNull

/** The real module graph must resolve on every platform (Android host, iOS simulator). */
abstract class AppModulesContract {
    /** Adds what the platform needs before the modules load, such as the Android context. */
    protected abstract fun KoinApplication.configurePlatform()

    @Test
    fun startViewModel_resolvesFromTheAppModules() {
        val app = createKoin()

        assertNotNull(app.koin.get<StartViewModel>())
        app.close()
    }

    @Test
    fun apiKeyViewModel_resolvesFromTheAppModules() {
        val app = createKoin()

        assertNotNull(app.koin.get<ApiKeyViewModel>())
        app.close()
    }

    @Test
    fun appDatabase_resolvesFromTheAppModules() {
        val app = createKoin()

        assertNotNull(app.koin.get<AppDatabase>())
        app.close()
    }

    @Test
    fun sessionViewModel_resolvesFromTheAppModules() {
        val app = createKoin()

        assertNotNull(app.koin.get<SessionViewModel> { parametersOf(SavedStateHandle()) })
        app.close()
    }

    @Test
    fun settingsViewModel_resolvesFromTheAppModules() {
        val app = createKoin()

        assertNotNull(app.koin.get<SettingsViewModel>())
        app.close()
    }

    @Test
    fun onboardingLanguagesViewModel_resolvesFromTheAppModules() {
        val app = createKoin()

        assertNotNull(app.koin.get<OnboardingLanguagesViewModel>())
        app.close()
    }

    @Test
    fun onboardingDoneViewModel_resolvesFromTheAppModules() {
        val app = createKoin()

        assertNotNull(app.koin.get<OnboardingDoneViewModel>())
        app.close()
    }

    @Test
    fun themeViewModel_resolvesFromTheAppModules() {
        val app = createKoin()

        assertNotNull(app.koin.get<ThemeViewModel>())
        app.close()
    }

    @Test
    fun practiceGateViewModel_resolvesFromTheAppModules() {
        val app = createKoin()

        assertNotNull(app.koin.get<PracticeGateViewModel>())
        app.close()
    }

    @Test
    fun setupViewModel_resolvesFromTheAppModules() {
        val app = createKoin()

        assertNotNull(app.koin.get<SetupViewModel>())
        app.close()
    }

    private fun createKoin() =
        koinApplication {
            configurePlatform()
            modules(appModules)
        }
}

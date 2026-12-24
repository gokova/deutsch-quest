package com.gokova.deutschquest.di

import com.gokova.deutschquest.core.database.AppDatabase
import com.gokova.deutschquest.feature.onboarding.presentation.ApiKeyViewModel
import com.gokova.deutschquest.feature.practice.presentation.SessionViewModel
import com.gokova.deutschquest.navigation.StartViewModel
import org.koin.core.KoinApplication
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

        assertNotNull(app.koin.get<SessionViewModel>())
        app.close()
    }

    private fun createKoin() =
        koinApplication {
            configurePlatform()
            modules(appModules)
        }
}

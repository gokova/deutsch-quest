package com.gokova.deutschquest.di

import com.gokova.deutschquest.ThemeViewModel
import com.gokova.deutschquest.core.ai.di.aiModule
import com.gokova.deutschquest.core.database.databaseModule
import com.gokova.deutschquest.core.security.securityModule
import com.gokova.deutschquest.feature.onboarding.di.onboardingFeatureModule
import com.gokova.deutschquest.feature.onboarding.di.settingsDataStoreModule
import com.gokova.deutschquest.feature.practice.di.practiceFeatureModule
import com.gokova.deutschquest.feature.practice.domain.TutorLanguageSource
import com.gokova.deutschquest.navigation.PracticeGateViewModel
import com.gokova.deutschquest.navigation.StartViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.core.module.dsl.bind
import org.koin.dsl.module

internal val appModule =
    module {
        viewModelOf(::StartViewModel)
        viewModelOf(::PracticeGateViewModel)
        viewModelOf(::ThemeViewModel)
        singleOf(::SettingsTutorLanguageSource) { bind<TutorLanguageSource>() }
    }

val appModules =
    listOf(
        securityModule,
        databaseModule,
        aiModule,
        settingsDataStoreModule,
        onboardingFeatureModule,
        practiceFeatureModule,
        appModule,
    )

fun initKoin(config: KoinAppDeclaration? = null) {
    try {
        startKoin {
            config?.invoke(this)
            modules(appModules)
        }
    } catch (_: Exception) {
        // Koin already started
    }
}

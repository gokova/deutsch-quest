package com.gokova.deutschquest.feature.onboarding.di

import com.gokova.deutschquest.feature.onboarding.data.repository.ApiKeyRepositoryImpl
import com.gokova.deutschquest.feature.onboarding.domain.repository.ApiKeyRepository
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveMaskedApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveOnboardingDoneUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveThemeUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveTutorLanguageUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.RemoveApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SaveApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SetOnboardingDoneUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SetThemeUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SetTutorLanguageUseCase
import com.gokova.deutschquest.feature.onboarding.presentation.ApiKeyViewModel
import com.gokova.deutschquest.feature.onboarding.presentation.OnboardingDoneViewModel
import com.gokova.deutschquest.feature.onboarding.presentation.OnboardingLanguagesViewModel
import com.gokova.deutschquest.feature.onboarding.presentation.SettingsViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * Bindings owned by `:feature:onboarding`: the key repository/use cases, plus Onboarding and
 * Settings. Never includes [com.gokova.deutschquest.feature.onboarding.di.settingsDataStoreModule]
 * itself (that one is platform-specific and loaded only by the app), so tests can swap in a
 * [com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository] fake the
 * same way they swap [com.gokova.deutschquest.core.security.ApiKeyStore].
 */
val onboardingFeatureModule =
    module {
        singleOf(::ApiKeyRepositoryImpl) { bind<ApiKeyRepository>() }
        factoryOf(::SaveApiKeyUseCase)
        factoryOf(::ObserveMaskedApiKeyUseCase)
        factoryOf(::RemoveApiKeyUseCase)
        factoryOf(::ObserveOnboardingDoneUseCase)
        factoryOf(::SetOnboardingDoneUseCase)
        factoryOf(::ObserveThemeUseCase)
        factoryOf(::SetThemeUseCase)
        factoryOf(::ObserveTutorLanguageUseCase)
        factoryOf(::SetTutorLanguageUseCase)
        viewModelOf(::ApiKeyViewModel)
        viewModelOf(::OnboardingDoneViewModel)
        viewModelOf(::OnboardingLanguagesViewModel)
        viewModelOf(::SettingsViewModel)
    }

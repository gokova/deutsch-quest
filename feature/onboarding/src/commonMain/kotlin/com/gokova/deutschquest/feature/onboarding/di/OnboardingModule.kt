package com.gokova.deutschquest.feature.onboarding.di

import com.gokova.deutschquest.feature.onboarding.data.repository.ApiKeyRepositoryImpl
import com.gokova.deutschquest.feature.onboarding.domain.repository.ApiKeyRepository
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveMaskedApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SaveApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.presentation.ApiKeyViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val onboardingFeatureModule =
    module {
        singleOf(::ApiKeyRepositoryImpl) { bind<ApiKeyRepository>() }
        factoryOf(::SaveApiKeyUseCase)
        factoryOf(::ObserveMaskedApiKeyUseCase)
        viewModelOf(::ApiKeyViewModel)
    }

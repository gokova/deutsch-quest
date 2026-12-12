package com.gokova.deutschquest.feature.template.di

import com.gokova.deutschquest.feature.template.data.datasource.TemplateCounterDataSource
import com.gokova.deutschquest.feature.template.data.repository.TemplateCounterRepositoryImpl
import com.gokova.deutschquest.feature.template.domain.repository.TemplateCounterRepository
import com.gokova.deutschquest.feature.template.domain.usecase.DecrementCounterUseCase
import com.gokova.deutschquest.feature.template.domain.usecase.GetCounterUseCase
import com.gokova.deutschquest.feature.template.domain.usecase.IncrementCounterUseCase
import com.gokova.deutschquest.feature.template.domain.usecase.ResetCounterUseCase
import com.gokova.deutschquest.feature.template.presentation.TemplateCounterViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val templateFeatureModule =
    module {
        singleOf(::TemplateCounterDataSource)
        singleOf(::TemplateCounterRepositoryImpl) { bind<TemplateCounterRepository>() }
        factoryOf(::GetCounterUseCase)
        factoryOf(::IncrementCounterUseCase)
        factoryOf(::DecrementCounterUseCase)
        factoryOf(::ResetCounterUseCase)
        viewModelOf(::TemplateCounterViewModel)
    }

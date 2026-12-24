package com.gokova.deutschquest.feature.practice.di

import com.gokova.deutschquest.feature.practice.data.SessionRepositoryImpl
import com.gokova.deutschquest.feature.practice.data.SystemPracticeClock
import com.gokova.deutschquest.feature.practice.domain.PracticeClock
import com.gokova.deutschquest.feature.practice.domain.TurnPolicy
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository
import com.gokova.deutschquest.feature.practice.domain.usecase.GetSessionSnapshotUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.PlayTurnUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.StartSessionUseCase
import com.gokova.deutschquest.feature.practice.presentation.SessionViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val practiceFeatureModule =
    module {
        singleOf(::SessionRepositoryImpl) { bind<SessionRepository>() }
        singleOf(::SystemPracticeClock) { bind<PracticeClock>() }
        factoryOf(::TurnPolicy)
        factoryOf(::StartSessionUseCase)
        factoryOf(::PlayTurnUseCase)
        factoryOf(::GetSessionSnapshotUseCase)
        viewModelOf(::SessionViewModel)
    }

package com.gokova.deutschquest.feature.practice.di

import com.gokova.deutschquest.feature.practice.data.SessionRepositoryImpl
import com.gokova.deutschquest.feature.practice.data.SuggestionRepositoryImpl
import com.gokova.deutschquest.feature.practice.data.SystemPracticeClock
import com.gokova.deutschquest.feature.practice.domain.AppOpenTracker
import com.gokova.deutschquest.feature.practice.domain.PracticeClock
import com.gokova.deutschquest.feature.practice.domain.TurnPolicy
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository
import com.gokova.deutschquest.feature.practice.domain.repository.SuggestionRepository
import com.gokova.deutschquest.feature.practice.domain.usecase.GetSessionSnapshotUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.LeaveSessionUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.LoadSetupUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.PlayTurnUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.RefreshSuggestionsUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.StartSessionUseCase
import com.gokova.deutschquest.feature.practice.presentation.SessionViewModel
import com.gokova.deutschquest.feature.practice.presentation.SetupViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.core.module.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.onClose

/** Work that must finish even after its screen is gone: leaving, and chip suggestions. */
private val backgroundScope = named("practiceBackgroundScope")

val practiceFeatureModule =
    module {
        single(backgroundScope) {
            CoroutineScope(SupervisorJob() + Dispatchers.Default)
        } onClose { it?.cancel() }
        singleOf(::SessionRepositoryImpl) { bind<SessionRepository>() }
        singleOf(::SuggestionRepositoryImpl) { bind<SuggestionRepository>() }
        singleOf(::SystemPracticeClock) { bind<PracticeClock>() }
        // Created with Koin, so the cold open is timed from process start.
        single(createdAtStart = true) { AppOpenTracker(get()) }
        factoryOf(::TurnPolicy)
        factoryOf(::StartSessionUseCase)
        factoryOf(::PlayTurnUseCase)
        factoryOf(::GetSessionSnapshotUseCase)
        factoryOf(::LoadSetupUseCase)
        single { LeaveSessionUseCase(get(), get(), get(backgroundScope), get()) }
        single { RefreshSuggestionsUseCase(get(), get(), get(), get(backgroundScope)) }
        viewModelOf(::SessionViewModel)
        viewModelOf(::SetupViewModel)
    }

package com.gokova.deutschquest.di

import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveTutorLanguageUseCase
import com.gokova.deutschquest.feature.practice.domain.TutorLanguageSource
import kotlinx.coroutines.flow.first

/** Hands Practice the tutor language stored by onboarding and Settings. */
class SettingsTutorLanguageSource(
    private val observeTutorLanguage: ObserveTutorLanguageUseCase,
) : TutorLanguageSource {
    override suspend fun current(): TutorLanguage =
        when (observeTutorLanguage().first()) {
            AppLanguage.ENGLISH -> TutorLanguage.ENGLISH
            AppLanguage.GERMAN -> TutorLanguage.GERMAN
            AppLanguage.TURKISH -> TutorLanguage.TURKISH
        }
}

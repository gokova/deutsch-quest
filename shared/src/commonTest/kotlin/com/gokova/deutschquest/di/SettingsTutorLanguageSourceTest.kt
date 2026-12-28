package com.gokova.deutschquest.di

import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveTutorLanguageUseCase
import com.gokova.deutschquest.navigation.fake.FakeSettingsRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class SettingsTutorLanguageSourceTest {
    @Test
    fun eachStoredLanguage_isTheTutorsLanguage() =
        runTest {
            val expected =
                mapOf(
                    AppLanguage.ENGLISH to TutorLanguage.ENGLISH,
                    AppLanguage.GERMAN to TutorLanguage.GERMAN,
                    AppLanguage.TURKISH to TutorLanguage.TURKISH,
                )

            AppLanguage.entries.forEach { stored ->
                val settings = FakeSettingsRepository(tutorLanguage = stored)
                val source = SettingsTutorLanguageSource(ObserveTutorLanguageUseCase(settings))

                assertEquals(expected.getValue(stored), source.current())
            }
        }
}

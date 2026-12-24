package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import kotlin.test.Test
import kotlin.test.assertEquals

/** Smoke test of the stateless onboarding languages step; every platform runs it. */
@OptIn(ExperimentalTestApi::class)
abstract class OnboardingLanguagesContentContract {
    @Test
    fun defaultsToEnglishSelected_withGermanAndTurkishAlsoOffered() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    OnboardingLanguagesContent(
                        tutorLanguage = AppLanguage.ENGLISH,
                        onTutorLanguageSelected = {},
                        onNext = {},
                    )
                }
            }

            onNodeWithTag(ONBOARDING_TUTOR_LANGUAGE_PREFIX_TAG + "en").assertIsSelected()
            onNodeWithTag(ONBOARDING_TUTOR_LANGUAGE_PREFIX_TAG + "de").assertIsNotSelected()
            onNodeWithTag(ONBOARDING_TUTOR_LANGUAGE_PREFIX_TAG + "tr").assertIsNotSelected()
            onNodeWithContentDescription("English").assertExists()
            onNodeWithContentDescription("German").assertExists()
            onNodeWithContentDescription("Turkish").assertExists()
        }

    @Test
    fun onlyTheSelectedLanguage_isMarkedSelected() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    OnboardingLanguagesContent(
                        tutorLanguage = AppLanguage.GERMAN,
                        onTutorLanguageSelected = {},
                        onNext = {},
                    )
                }
            }

            onNodeWithTag(ONBOARDING_TUTOR_LANGUAGE_PREFIX_TAG + "de").assertIsSelected()
            onNodeWithTag(ONBOARDING_TUTOR_LANGUAGE_PREFIX_TAG + "en").assertIsNotSelected()
            onNodeWithTag(ONBOARDING_TUTOR_LANGUAGE_PREFIX_TAG + "tr").assertIsNotSelected()
        }

    @Test
    fun tappingGerman_reportsTheSelection() =
        runComposeUiTest {
            var selected: AppLanguage? = null
            setContent {
                DeutschQuestTheme {
                    OnboardingLanguagesContent(
                        tutorLanguage = AppLanguage.ENGLISH,
                        onTutorLanguageSelected = { selected = it },
                        onNext = {},
                    )
                }
            }

            onNodeWithTag(ONBOARDING_TUTOR_LANGUAGE_PREFIX_TAG + "de").performClick()

            assertEquals(AppLanguage.GERMAN, selected)
        }

    @Test
    fun tappingTurkish_reportsTheSelection() =
        runComposeUiTest {
            var selected: AppLanguage? = null
            setContent {
                DeutschQuestTheme {
                    OnboardingLanguagesContent(
                        tutorLanguage = AppLanguage.ENGLISH,
                        onTutorLanguageSelected = { selected = it },
                        onNext = {},
                    )
                }
            }

            onNodeWithTag(ONBOARDING_TUTOR_LANGUAGE_PREFIX_TAG + "tr").performClick()

            assertEquals(AppLanguage.TURKISH, selected)
        }

    @Test
    fun next_alwaysProceeds_regardlessOfSelection() =
        runComposeUiTest {
            val tutorLanguage = mutableStateOf(AppLanguage.ENGLISH)
            var nextTaps = 0
            setContent {
                DeutschQuestTheme {
                    OnboardingLanguagesContent(
                        tutorLanguage = tutorLanguage.value,
                        onTutorLanguageSelected = { tutorLanguage.value = it },
                        onNext = { nextTaps++ },
                    )
                }
            }

            // No selection made: Next still proceeds.
            onNodeWithTag(ONBOARDING_NEXT_TAG).performClick()
            assertEquals(1, nextTaps)

            onNodeWithTag(ONBOARDING_TUTOR_LANGUAGE_PREFIX_TAG + "de").performClick()
            onNodeWithTag(ONBOARDING_NEXT_TAG).performClick()
            assertEquals(2, nextTaps)
        }

    @Test
    fun removedInterfaceLanguageLabel_isNotShown() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    OnboardingLanguagesContent(
                        tutorLanguage = AppLanguage.ENGLISH,
                        onTutorLanguageSelected = {},
                        onNext = {},
                    )
                }
            }

            onNode(hasText("Interface language", substring = true)).assertDoesNotExist()
        }
}

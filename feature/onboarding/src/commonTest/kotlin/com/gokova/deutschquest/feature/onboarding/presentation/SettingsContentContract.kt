package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import kotlin.test.Test
import kotlin.test.assertEquals

/** Smoke test of the stateless Settings screen; every platform runs it (Android host, iOS
 * simulator). Covers E01-REQ-25 (Remove key, with confirm dialog), the key section navigating
 * to the shared key screen instead of embedding it (fixes the Settings push-off-screen bug),
 * and E01-REQ-27/28 (the interface-language row's visibility is driven purely by
 * [SettingsUiState.showsInterfaceLanguageRow]). */
@OptIn(ExperimentalTestApi::class)
abstract class SettingsContentContract {
    @Test
    fun noKeyStored_showsAddKeyLink_andTappingItRequestsTheKeyScreen() =
        runComposeUiTest {
            var replaceKeyRequests = 0
            setContent {
                DeutschQuestTheme {
                    SettingsContent(
                        uiState = SettingsUiState(maskedKey = null),
                        actions = testActions(onReplaceKey = { replaceKeyRequests++ }),
                    )
                }
            }

            onNodeWithTag(SETTINGS_KEY_MASKED_TAG).assertDoesNotExist()
            onNodeWithTag(SETTINGS_KEY_REPLACE_TAG).assertDoesNotExist()
            onNodeWithTag(SETTINGS_KEY_ADD_TAG).performClick()

            assertEquals(1, replaceKeyRequests)
        }

    @Test
    fun keyStored_showsMaskedKeyWithReplaceAndRemove_andReplaceRequestsTheKeyScreen() =
        runComposeUiTest {
            var replaceKeyRequests = 0
            setContent {
                DeutschQuestTheme {
                    SettingsContent(
                        uiState = SettingsUiState(maskedKey = "••••1111"),
                        actions = testActions(onReplaceKey = { replaceKeyRequests++ }),
                    )
                }
            }

            onNodeWithTag(SETTINGS_KEY_ADD_TAG).assertDoesNotExist()
            onNodeWithTag(SETTINGS_KEY_MASKED_TAG).assertExists()
            onNodeWithTag(SETTINGS_KEY_REPLACE_TAG).performClick()

            assertEquals(1, replaceKeyRequests)
        }

    @Test
    fun removeTapped_opensTheConfirmationDialog() =
        runComposeUiTest {
            var removeTapped = 0
            setContent {
                DeutschQuestTheme {
                    SettingsContent(
                        uiState = SettingsUiState(maskedKey = "••••1111"),
                        actions = testActions(onRemoveTapped = { removeTapped++ }),
                    )
                }
            }

            onNodeWithTag(SETTINGS_KEY_REMOVE_CONFIRM_TAG).assertDoesNotExist()
            onNodeWithTag(SETTINGS_KEY_REMOVE_TAG).performClick()

            assertEquals(1, removeTapped)
        }

    @Test
    fun removeConfirmationShown_cancelDismissesWithoutRemoving() =
        runComposeUiTest {
            var removeConfirmed = 0
            var removeCancelled = 0
            setContent {
                DeutschQuestTheme {
                    SettingsContent(
                        uiState =
                            SettingsUiState(
                                maskedKey = "••••1111",
                                showingRemoveConfirm = true,
                            ),
                        actions =
                            testActions(
                                onRemoveCancelled = { removeCancelled++ },
                                onRemoveConfirmed = { removeConfirmed++ },
                            ),
                    )
                }
            }

            onNodeWithTag(SETTINGS_KEY_REMOVE_CANCEL_TAG).performClick()

            assertEquals(1, removeCancelled)
            assertEquals(0, removeConfirmed)
        }

    @Test
    fun removeConfirmationShown_confirmRemovesTheKey() =
        runComposeUiTest {
            var removeConfirmed = 0
            var removeCancelled = 0
            setContent {
                DeutschQuestTheme {
                    SettingsContent(
                        uiState =
                            SettingsUiState(
                                maskedKey = "••••1111",
                                showingRemoveConfirm = true,
                            ),
                        actions =
                            testActions(
                                onRemoveCancelled = { removeCancelled++ },
                                onRemoveConfirmed = { removeConfirmed++ },
                            ),
                    )
                }
            }

            onNodeWithTag(SETTINGS_KEY_REMOVE_CONFIRM_TAG).performClick()

            assertEquals(1, removeConfirmed)
            assertEquals(0, removeCancelled)
        }

    @Test
    fun interfaceLanguageRow_shownWhenFlagIsTrue() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    SettingsContent(
                        uiState =
                            SettingsUiState(
                                maskedKey = "••••1111",
                                showsInterfaceLanguageRow = true,
                            ),
                        actions = testActions(),
                    )
                }
            }

            onNodeWithTag(SETTINGS_INTERFACE_LANGUAGE_ROW_TAG).assertExists()
        }

    @Test
    fun interfaceLanguageRow_hiddenWhenFlagIsFalse() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    SettingsContent(
                        uiState =
                            SettingsUiState(
                                maskedKey = "••••1111",
                                showsInterfaceLanguageRow = false,
                            ),
                        actions = testActions(),
                    )
                }
            }

            onNodeWithTag(SETTINGS_INTERFACE_LANGUAGE_ROW_TAG).assertDoesNotExist()
        }

    @Test
    fun tutorLanguageRow_marksOnlyTheSelectedLanguageAsSelected() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    SettingsContent(
                        uiState = SettingsUiState(tutorLanguage = AppLanguage.GERMAN),
                        actions = testActions(),
                    )
                }
            }

            onNodeWithTag(SETTINGS_TUTOR_LANGUAGE_PREFIX_TAG + "de").assertIsSelected()
            onNodeWithTag(SETTINGS_TUTOR_LANGUAGE_PREFIX_TAG + "en").assertIsNotSelected()
            onNodeWithTag(SETTINGS_TUTOR_LANGUAGE_PREFIX_TAG + "tr").assertIsNotSelected()
        }

    @Test
    fun themeRow_marksOnlyTheSelectedThemeAsSelected() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    SettingsContent(
                        uiState = SettingsUiState(theme = ThemePreference.DARK),
                        actions = testActions(),
                    )
                }
            }

            onNodeWithTag(SETTINGS_THEME_DARK_TAG).assertIsSelected()
            onNodeWithTag(SETTINGS_THEME_SYSTEM_TAG).assertIsNotSelected()
            onNodeWithTag(SETTINGS_THEME_LIGHT_TAG).assertIsNotSelected()
        }

    @Test
    fun themeRow_marksSystemAndLightAsSelected_andReportsClicks() =
        runComposeUiTest {
            val clicked = mutableListOf<ThemePreference>()
            setContent {
                DeutschQuestTheme {
                    SettingsContent(
                        uiState = SettingsUiState(theme = ThemePreference.LIGHT),
                        actions = testActions(onThemeSelected = { clicked += it }),
                    )
                }
            }

            onNodeWithTag(SETTINGS_THEME_LIGHT_TAG).assertIsSelected()
            onNodeWithTag(SETTINGS_THEME_SYSTEM_TAG).assertIsNotSelected()
            onNodeWithTag(SETTINGS_THEME_DARK_TAG).assertIsNotSelected()

            onNodeWithTag(SETTINGS_THEME_SYSTEM_TAG).performClick()
            onNodeWithTag(SETTINGS_THEME_LIGHT_TAG).performClick()

            assertEquals(listOf(ThemePreference.SYSTEM, ThemePreference.LIGHT), clicked)
        }

    @Test
    fun versionRow_showsVersionName() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    SettingsContent(
                        uiState = SettingsUiState(versionName = "0.2.0"),
                        actions = testActions(),
                    )
                }
            }

            onNodeWithTag(SETTINGS_VERSION_TAG).assertTextContains("0.2.0", substring = true)
        }

    @Test
    fun tappingBackThemeLanguageAndHelp_reportsCallbacks() =
        runComposeUiTest {
            var backs = 0
            var helps = 0
            var selectedTheme: ThemePreference? = null
            var selectedLanguage: AppLanguage? = null
            setContent {
                DeutschQuestTheme {
                    SettingsContent(
                        uiState = SettingsUiState(),
                        actions =
                            testActions(
                                onBack = { backs++ },
                                onThemeSelected = { selectedTheme = it },
                                onTutorLanguageSelected = { selectedLanguage = it },
                                onShowByok = { helps++ },
                            ),
                    )
                }
            }

            onNodeWithTag(SETTINGS_BACK_TAG).performClick()
            onNodeWithTag(SETTINGS_THEME_DARK_TAG).performClick()
            onNodeWithTag(SETTINGS_TUTOR_LANGUAGE_PREFIX_TAG + "tr").performClick()
            onNodeWithTag(SETTINGS_KEY_HELP_TAG).performClick()

            assertEquals(1, backs)
            assertEquals(1, helps)
            assertEquals(ThemePreference.DARK, selectedTheme)
            assertEquals(AppLanguage.TURKISH, selectedLanguage)
        }

    private fun testActions(
        onBack: () -> Unit = {},
        onReplaceKey: () -> Unit = {},
        onThemeSelected: (ThemePreference) -> Unit = {},
        onTutorLanguageSelected: (AppLanguage) -> Unit = {},
        onRemoveTapped: () -> Unit = {},
        onRemoveCancelled: () -> Unit = {},
        onRemoveConfirmed: () -> Unit = {},
        onShowByok: (() -> Unit)? = null,
    ) = SettingsActions(
        onBack = onBack,
        onReplaceKey = onReplaceKey,
        onThemeSelected = onThemeSelected,
        onTutorLanguageSelected = onTutorLanguageSelected,
        onRemoveTapped = onRemoveTapped,
        onRemoveCancelled = onRemoveCancelled,
        onRemoveConfirmed = onRemoveConfirmed,
        onShowByok = onShowByok,
    )
}

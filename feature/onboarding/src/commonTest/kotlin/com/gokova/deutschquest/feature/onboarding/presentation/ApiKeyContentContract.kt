package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** Smoke test of the stateless key screen; every platform runs it (Android host, iOS simulator). */
@OptIn(ExperimentalTestApi::class)
abstract class ApiKeyContentContract {
    @Test
    fun emptyForm_showsDisabledSaveAndNoMaskedKey() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        ApiKeyUiState.Content(input = "", maskedKey = null),
                        ApiKeyActions(),
                    )
                }
            }

            onNodeWithTag(KEY_FIELD_TAG).assertExists()
            onNodeWithTag(KEY_SAVE_TAG).assertIsNotEnabled()
            onNodeWithTag(KEY_MASKED_TAG).assertDoesNotExist()
            onNodeWithTag(KEY_ERROR_TAG).assertDoesNotExist()
        }

    @Test
    fun storedKey_isShownMasked() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        ApiKeyUiState.Content(input = "", maskedKey = "••••••••c123"),
                        ApiKeyActions(),
                    )
                }
            }

            onNodeWithTag(KEY_MASKED_TAG).assertExists()
            onNodeWithTag(KEY_MASKED_TAG).assertTextContains("••••••••c123", substring = true)
        }

    @Test
    fun keyField_isAPasswordFieldAndNeverShowsTheTypedKey() =
        runComposeUiTest {
            val typed = mutableStateOf("")
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        uiState = ApiKeyUiState.Content(input = typed.value, maskedKey = null),
                        actions = ApiKeyActions(onInputChange = { typed.value = it }),
                    )
                }
            }

            onNodeWithTag(KEY_FIELD_TAG).performTextInput("abc123-secret")

            onNodeWithTag(KEY_FIELD_TAG)
                .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
                .assert(
                    SemanticsMatcher("shows only bullets") { node ->
                        val shown = node.config[SemanticsProperties.EditableText].text
                        shown.isNotEmpty() && shown.all { it == '•' }
                    },
                )
        }

    @Test
    fun typingAndSaving_reportsTheTypedKeyAndTheSaveTap() =
        runComposeUiTest {
            val typed = mutableStateOf("")
            var saves = 0
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        uiState = ApiKeyUiState.Content(input = typed.value, maskedKey = null),
                        actions =
                            ApiKeyActions(
                                onInputChange = { typed.value = it },
                                onSave = { saves++ },
                            ),
                    )
                }
            }

            onNodeWithTag(KEY_FIELD_TAG).performTextInput("abc123")
            onNodeWithTag(KEY_SAVE_TAG).assertIsEnabled().performClick()

            assertEquals("abc123", typed.value)
            assertEquals(1, saves)
        }

    @Test
    fun loading_showsNoForm() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        ApiKeyUiState.Loading,
                        ApiKeyActions(),
                    )
                }
            }

            onNodeWithTag(KEY_FIELD_TAG).assertDoesNotExist()
        }

    @Test
    fun saveFailed_showsErrorMessage() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        ApiKeyUiState.Content(
                            input = "abc123",
                            maskedKey = null,
                            saveFailed = true,
                        ),
                        ApiKeyActions(),
                    )
                }
            }

            onNodeWithTag(KEY_ERROR_TAG).assertExists()
        }

    @Test
    fun noSkipOrByokCallbacks_hidesBothButtons() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        ApiKeyUiState.Content(input = "", maskedKey = null),
                        ApiKeyActions(),
                    )
                }
            }

            onNodeWithTag(KEY_SKIP_TAG).assertDoesNotExist()
            onNodeWithTag(KEY_BYOK_HELP_TAG).assertDoesNotExist()
        }

    @Test
    fun skipAndByokCallbacks_areReachableFromTheirButtons() =
        runComposeUiTest {
            var skips = 0
            var byokOpens = 0
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        uiState = ApiKeyUiState.Content(input = "", maskedKey = null),
                        actions = ApiKeyActions(),
                        navActions = ApiKeyNavActions(onSkip = { skips++ }, onShowByok = { byokOpens++ }),
                    )
                }
            }

            onNodeWithTag(KEY_SKIP_TAG).performClick()
            onNodeWithTag(KEY_BYOK_HELP_TAG).performClick()

            assertEquals(1, skips)
            assertEquals(1, byokOpens)
        }

    @Test
    fun noStoredKey_hidesContinueEvenWithTheCallback() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        uiState = ApiKeyUiState.Content(input = "", maskedKey = null),
                        actions = ApiKeyActions(),
                        navActions = ApiKeyNavActions(onContinueWithExistingKey = {}),
                    )
                }
            }

            onNodeWithTag(KEY_CONTINUE_TAG).assertDoesNotExist()
        }

    @Test
    fun storedKeyWithContinueCallback_showsContinue_andReachesItWithoutTyping() =
        runComposeUiTest {
            var continues = 0
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        uiState = ApiKeyUiState.Content(input = "", maskedKey = "••••••••c123"),
                        actions = ApiKeyActions(),
                        navActions = ApiKeyNavActions(onContinueWithExistingKey = { continues++ }),
                    )
                }
            }

            onNodeWithTag(KEY_SAVE_TAG).assertDoesNotExist()
            onNodeWithTag(KEY_CONTINUE_TAG).performClick()

            assertEquals(1, continues)
        }

    @Test
    fun storedKeyWithContinueCallback_typingNewKeySwitchesNextToSaveKey_whileKeepingSkip() =
        runComposeUiTest {
            val typed = mutableStateOf("")
            var saves = 0
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        uiState =
                            ApiKeyUiState.Content(
                                input = typed.value,
                                maskedKey = "••••••••c123",
                            ),
                        actions =
                            ApiKeyActions(
                                onInputChange = { typed.value = it },
                                onSave = { saves++ },
                            ),
                        navActions =
                            ApiKeyNavActions(
                                onSkip = {},
                                onContinueWithExistingKey = {},
                            ),
                    )
                }
            }

            onNodeWithTag(KEY_CONTINUE_TAG).assertExists()
            onNodeWithTag(KEY_SAVE_TAG).assertDoesNotExist()
            onNodeWithTag(KEY_SKIP_TAG).assertExists()

            onNodeWithTag(KEY_FIELD_TAG).performTextInput("new-key")

            onNodeWithTag(KEY_CONTINUE_TAG).assertDoesNotExist()
            onNodeWithTag(KEY_SAVE_TAG).assertIsEnabled().performClick()
            onNodeWithTag(KEY_SKIP_TAG).assertExists()
            assertEquals(1, saves)
        }

    @Test
    fun storedKey_withoutContinueCallback_hidesContinue() =
        runComposeUiTest {
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        uiState = ApiKeyUiState.Content(input = "", maskedKey = "••••••••c123"),
                        actions = ApiKeyActions(),
                    )
                }
            }

            onNodeWithTag(KEY_CONTINUE_TAG).assertDoesNotExist()
        }

    @Test
    fun whitespaceInput_keepsSaveDisabled_andDoneActionSubmitsWhenValid() =
        runComposeUiTest {
            val typed = mutableStateOf("   ")
            var saves = 0
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        uiState = ApiKeyUiState.Content(input = typed.value, maskedKey = null),
                        actions =
                            ApiKeyActions(
                                onInputChange = { typed.value = it },
                                onSave = { saves++ },
                            ),
                    )
                }
            }

            onNodeWithTag(KEY_SAVE_TAG).assertIsNotEnabled()

            typed.value = "abc123"
            onNodeWithTag(KEY_FIELD_TAG).performImeAction()

            assertEquals(1, saves)
        }

    @Test
    fun whileSaving_continueAndSkipButtonsAreDisabled() =
        runComposeUiTest {
            val input = mutableStateOf("abc123")
            setContent {
                DeutschQuestTheme {
                    ApiKeyContent(
                        uiState =
                            ApiKeyUiState.Content(
                                input = input.value,
                                maskedKey = "••••••••c123",
                                isSaving = true,
                            ),
                        actions = ApiKeyActions(),
                        navActions =
                            ApiKeyNavActions(
                                onSkip = {},
                                onContinueWithExistingKey = {},
                            ),
                    )
                }
            }

            onNodeWithTag(KEY_SAVE_TAG).assertIsNotEnabled()
            onNodeWithTag(KEY_SKIP_TAG).assertIsNotEnabled()

            input.value = ""
            onNodeWithTag(KEY_CONTINUE_TAG).assertIsNotEnabled()
            onNodeWithTag(KEY_SKIP_TAG).assertIsNotEnabled()
        }
}

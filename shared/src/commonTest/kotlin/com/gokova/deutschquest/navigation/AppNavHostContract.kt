package com.gokova.deutschquest.navigation

import com.gokova.deutschquest.core.ai.domain.TutorException
import com.gokova.deutschquest.core.ai.domain.TutorError
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import com.gokova.deutschquest.core.ai.domain.ReplyGrade
import com.gokova.deutschquest.core.ai.domain.Suggestions
import kotlin.test.assertEquals
import androidx.compose.ui.test.performScrollTo
import com.gokova.deutschquest.feature.practice.domain.TutorLanguageSource
import com.gokova.deutschquest.feature.practice.domain.repository.SuggestionRepository
import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.navigation.fake.FakeSuggestionRepository
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.ReplyItem
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TokenUsage
import com.gokova.deutschquest.core.ai.domain.TutorProvider
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.security.ApiKeyStore
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.di.appModule
import com.gokova.deutschquest.feature.onboarding.di.onboardingFeatureModule
import com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository
import com.gokova.deutschquest.feature.practice.di.practiceFeatureModule
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository
import com.gokova.deutschquest.feature.practice.navigation.SessionRoute
import com.gokova.deutschquest.navigation.fake.FakeApiKeyStore
import com.gokova.deutschquest.navigation.fake.FakeSessionRepository
import com.gokova.deutschquest.navigation.fake.FakeSettingsRepository
import com.gokova.deutschquest.navigation.fake.FakeTutorProvider
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.koin.compose.KoinIsolatedContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue

// The English texts below come from the features' values/strings.xml.
internal const val SAVE_KEY = "Save key"
internal const val KEY_SKIP = "Skip"
internal const val PRACTICE = "Practice"
internal const val LUECKENTEXT = "Lückentext"
private const val SETUP_START = "Start"
private const val OPEN_FAILED = "Could not open the exercise."
private const val UNREACHABLE = "No connection."
internal const val TYPED_KEY = "abc123-first-key-1111"
internal const val ONBOARDING_LANGUAGES_TITLE = "Languages"
internal const val ONBOARDING_NEXT = "Next"
internal const val ONBOARDING_DONE_TITLE = "All set"
private const val ONBOARDING_DONE_ACTION = "Done"
internal const val BYOK_TITLE = "Bring your own key"
private const val BYOK_ADD_KEY = "Add key"
private const val BYOK_NOT_NOW = "Not now"
private const val BYOK_GOT_IT = "Got it"
internal const val KEY_BYOK_HELP_DESCRIPTION = "Help"
private const val REMOVED_INTERFACE_LANGUAGE_LABEL = "Interface language: English"
private const val KEY_CONTINUE = "Next"
private const val SETTINGS_TITLE = "Settings"
private const val SETTINGS_BACK_DESCRIPTION = "Back"
private const val SETTINGS_ACTION_DESCRIPTION = "Settings"
private const val SETTINGS_ADD_KEY = "Add key"
private const val SETTINGS_REPLACE_KEY = "Replace"
private const val SETTINGS_REMOVE_KEY = "Remove"
private const val SETTINGS_REMOVE_CANCEL = "Cancel"
private const val SETTINGS_UPDATE_FAILED = "Could not update settings. Try again."
private const val NEW_KEY = "xyz987-new-key-9999"
private const val MASKED_INITIAL_KEY = "••••••••1111"
private const val MASKED_NEW_KEY = "••••••••9999"
private const val WAIT_TIMEOUT_MILLIS = 5_000L

/** Navigation smoke tests of the real nav host; every platform runs them. */
@OptIn(ExperimentalTestApi::class)
abstract class AppNavHostContract {
    private var koinApp: KoinApplication? = null

    @AfterTest
    fun closeKoin() {
        koinApp?.close()
        koinApp = null
    }

    @Test
    fun whileTheOnboardingFlagLoads_neitherScreenIsDrawn() =
        runComposeUiTest {
            val settings =
                object : SettingsRepository by FakeSettingsRepository(onboardingDone = true) {
                    override fun observeOnboardingDone(): Flow<Boolean> =
                        flow { awaitCancellation() }
                }

            showApp(FakeApiKeyStore(), onboardingDone = true, settingsRepository = settings)
            waitForIdle()

            onNodeWithText(PRACTICE).assertDoesNotExist()
            onNodeWithText(ONBOARDING_LANGUAGES_TITLE).assertDoesNotExist()
        }

    @Test
    fun freshInstall_opensOnboarding() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(), onboardingDone = false)

            waitForOne(hasText(ONBOARDING_LANGUAGES_TITLE))
            onNodeWithText(PRACTICE).assertDoesNotExist()
            // The interface language is never actually selectable here; showing it as a label
            // is misleading, since Settings' own interface-language row only opens the OS
            // per-app-language screen, it has no picker either.
            onNodeWithText(REMOVED_INTERFACE_LANGUAGE_LABEL).assertDoesNotExist()
        }

    @Test
    fun skippingTheKeyStep_thenNotNowOnTheByokDialog_finishesOnboardingWithoutAKey() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(null), onboardingDone = false)
            waitForOne(hasText(ONBOARDING_LANGUAGES_TITLE))
            onNodeWithText(ONBOARDING_NEXT).performClick()
            waitForOne(hasText(SAVE_KEY))

            onNodeWithText(KEY_SKIP).performClick()
            waitForOne(hasText(BYOK_TITLE))
            onNodeWithText(BYOK_NOT_NOW).performClick()

            waitForOne(hasText(ONBOARDING_DONE_TITLE))
            onNodeWithText(ONBOARDING_DONE_ACTION).performClick()
            waitForOne(hasText(PRACTICE))
        }

    @Test
    fun skippingTheKeyStep_thenAddKey_closesDialogAndStaysOnKeyStep() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(null), onboardingDone = false)
            waitForOne(hasText(ONBOARDING_LANGUAGES_TITLE))
            onNodeWithText(ONBOARDING_NEXT).performClick()
            waitForOne(hasText(SAVE_KEY))

            onNodeWithText(KEY_SKIP).performClick()
            waitForOne(hasText(BYOK_TITLE))
            onNodeWithText(BYOK_ADD_KEY).performClick()

            onNodeWithText(BYOK_TITLE).assertDoesNotExist()
            waitForOne(hasText(SAVE_KEY))
            onNodeWithText(ONBOARDING_DONE_TITLE).assertDoesNotExist()

            saveKey(TYPED_KEY)
            waitForOne(hasText(ONBOARDING_DONE_TITLE))
        }

    @Test
    fun helpDialog_fromKeyStep_isInformationOnly_withNoAddKeyOrNotNowButtons() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(null), onboardingDone = false)
            waitForOne(hasText(ONBOARDING_LANGUAGES_TITLE))
            onNodeWithText(ONBOARDING_NEXT).performClick()
            waitForOne(hasText(SAVE_KEY))

            onNodeWithContentDescription(KEY_BYOK_HELP_DESCRIPTION).performClick()
            waitForOne(hasText(BYOK_TITLE))

            onNodeWithText(BYOK_ADD_KEY).assertDoesNotExist()
            onNodeWithText(BYOK_NOT_NOW).assertDoesNotExist()
            onNodeWithText(BYOK_GOT_IT).performClick()

            waitForOne(hasText(SAVE_KEY))
        }

    @Test
    fun onboardingKeyStep_withAnAlreadyStoredKey_continuesWithoutForcingReentry() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(TYPED_KEY), onboardingDone = false)
            waitForOne(hasText(ONBOARDING_LANGUAGES_TITLE))
            onNodeWithText(ONBOARDING_NEXT).performClick()
            waitForOne(hasText(KEY_CONTINUE))
            onNodeWithText(SAVE_KEY).assertDoesNotExist()
            onNodeWithText(KEY_SKIP).assertExists()

            onNodeWithText(KEY_CONTINUE).performClick()

            waitForOne(hasText(ONBOARDING_DONE_TITLE))
            onNodeWithText(ONBOARDING_DONE_ACTION).performClick()
            waitForOne(hasText(PRACTICE))
        }

    @Test
    fun finishingOnboarding_storesTheFlagAndOpensPractice() =
        runComposeUiTest {
            val settings = FakeSettingsRepository(onboardingDone = false)
            var navController: NavHostController? = null
            showApp(
                store = FakeApiKeyStore(),
                onboardingDone = false,
                settingsRepository = settings,
                onNavController = { navController = it },
            )
            waitForOne(hasText(ONBOARDING_LANGUAGES_TITLE))

            onNodeWithText(ONBOARDING_NEXT).performClick()
            waitForOne(hasText(SAVE_KEY))
            saveKey(TYPED_KEY)
            waitForOne(hasText(ONBOARDING_DONE_TITLE))
            onNodeWithText(ONBOARDING_DONE_ACTION).performClick()

            waitForOne(hasText(PRACTICE))
            runTest { assertTrue(settings.observeOnboardingDone().first()) }
            runOnIdle { assertNull(navController?.previousBackStackEntry) }
        }

    @Test
    fun onboardingAlreadyDone_withAStoredKey_opensPracticeDirectly() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(TYPED_KEY), onboardingDone = true)

            waitForOne(hasText(PRACTICE))
            onNodeWithText(SAVE_KEY).assertDoesNotExist()
        }

    @Test
    fun settingsAction_opensSettings() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(TYPED_KEY), onboardingDone = true)
            waitForOne(hasText(PRACTICE))

            onNodeWithContentDescription(SETTINGS_ACTION_DESCRIPTION).performClick()

            waitForOne(hasText(SETTINGS_TITLE))
        }

    @Test
    fun onboardingStep1_defaultsEnglish_andPersistsSelectedTutorLanguageToSettings() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(null), onboardingDone = false)
            waitForOne(hasText(ONBOARDING_LANGUAGES_TITLE))

            onNodeWithText("EN").assertIsSelected()
            onNodeWithText("TR").performClick()
            onNodeWithText(ONBOARDING_NEXT).performClick()
            waitForOne(hasText(SAVE_KEY))
            onNodeWithText(KEY_SKIP).performClick()
            waitForOne(hasText(BYOK_TITLE))
            onNodeWithText(BYOK_NOT_NOW).performClick()
            waitForOne(hasText(ONBOARDING_DONE_TITLE))
            onNodeWithText(ONBOARDING_DONE_ACTION).performClick()

            waitForOne(hasText(PRACTICE))
            onNodeWithContentDescription(SETTINGS_ACTION_DESCRIPTION).performClick()
            waitForOne(hasText(SETTINGS_TITLE))

            onNodeWithText("TR").assertIsSelected()
        }

    @Test
    fun tappingReplaceAndRemoveInSettings_replacesAndClearsTheKey() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(TYPED_KEY), onboardingDone = true)
            waitForOne(hasText(PRACTICE))

            onNodeWithContentDescription(SETTINGS_ACTION_DESCRIPTION).performClick()
            waitForOne(hasText(SETTINGS_TITLE))
            waitForOne(hasText(MASKED_INITIAL_KEY))

            onNodeWithText(SETTINGS_REPLACE_KEY).performClick()
            waitForOne(hasText(SAVE_KEY))
            saveKey(NEW_KEY)

            waitForOne(hasText(SETTINGS_TITLE))
            waitForOne(hasText(MASKED_NEW_KEY))

            onNodeWithText(SETTINGS_REMOVE_KEY).performClick()
            onNodeWithText(SETTINGS_REMOVE_CANCEL).performClick()
            onNodeWithText(MASKED_NEW_KEY).assertExists()

            onNodeWithText(SETTINGS_REMOVE_KEY).performClick()
            onNode(hasText(SETTINGS_REMOVE_KEY) and hasAnyAncestor(isDialog())).performClick()

            waitForOne(hasText(SETTINGS_ADD_KEY))
            onNodeWithText(MASKED_NEW_KEY).assertDoesNotExist()

            onNodeWithContentDescription(SETTINGS_BACK_DESCRIPTION).performClick()
            waitForOne(hasText(PRACTICE))
            onNodeWithText(LUECKENTEXT).performClick()
            waitForOne(hasText(BYOK_TITLE))
        }

    @Test
    fun removingKeyInSettings_whenStoreFails_showsErrorSnackbarAndKeepsKey() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(TYPED_KEY, failOnClear = true), onboardingDone = true)
            waitForOne(hasText(PRACTICE))

            onNodeWithContentDescription(SETTINGS_ACTION_DESCRIPTION).performClick()
            waitForOne(hasText(SETTINGS_TITLE))
            waitForOne(hasText(MASKED_INITIAL_KEY))

            onNodeWithText(SETTINGS_REMOVE_KEY).performClick()
            onNode(hasText(SETTINGS_REMOVE_KEY) and hasAnyAncestor(isDialog())).performClick()

            waitForOne(hasText(SETTINGS_UPDATE_FAILED))
            onNodeWithText(MASKED_INITIAL_KEY).assertExists()
        }

    @Test
    fun keylessTileTap_opensByok_andAddKeyOpensTheKeyFieldDirectly() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(null), onboardingDone = true)
            waitForOne(hasText(PRACTICE))

            onNodeWithText(LUECKENTEXT).performClick()
            waitForOne(hasText(BYOK_TITLE))

            onNodeWithText(BYOK_ADD_KEY).performClick()

            waitForOne(hasText(SAVE_KEY))
            onNodeWithText(BYOK_TITLE).assertDoesNotExist()
            onNodeWithText(SETTINGS_TITLE).assertDoesNotExist()
        }

    @Test
    fun keylessTileTap_addKey_thenBack_returnsToPracticeWithoutStoringKey() =
        runComposeUiTest {
            var navController: NavHostController? = null
            showApp(
                store = FakeApiKeyStore(null),
                onboardingDone = true,
                onNavController = { navController = it },
            )
            waitForOne(hasText(PRACTICE))

            onNodeWithText(LUECKENTEXT).performClick()
            waitForOne(hasText(BYOK_TITLE))
            onNodeWithText(BYOK_ADD_KEY).performClick()
            waitForOne(hasText(SAVE_KEY))

            runOnIdle { navController?.popBackStack() }
            waitForOne(hasText(PRACTICE))

            onNodeWithText(LUECKENTEXT).performClick()
            waitForOne(hasText(BYOK_TITLE))
        }

    @Test
    fun keylessTileTap_notNow_closesDialogAndStaysOnPractice() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(null), onboardingDone = true)
            waitForOne(hasText(PRACTICE))

            onNodeWithText(LUECKENTEXT).performClick()
            waitForOne(hasText(BYOK_TITLE))

            onNodeWithText(BYOK_NOT_NOW).performClick()

            waitForOne(hasText(PRACTICE))
            onNodeWithText(BYOK_TITLE).assertDoesNotExist()
            onNodeWithText(SAVE_KEY).assertDoesNotExist()
        }

    @Test
    fun keylessTileTap_addKeyAndSave_thenTappingTileOpensSession() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(null), onboardingDone = true)
            waitForOne(hasText(PRACTICE))

            onNodeWithText(LUECKENTEXT).performClick()
            waitForOne(hasText(BYOK_TITLE))
            onNodeWithText(BYOK_ADD_KEY).performClick()
            waitForOne(hasText(SAVE_KEY))
            saveKey(TYPED_KEY)

            waitForOne(hasText(PRACTICE))
            startSession()

            waitForOne(hasText(OPEN_FAILED))
        }

    @Test
    fun tappingAddKeyInSettings_opensTheKeyScreen_andSavingReturnsToSettings() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(null), onboardingDone = true)
            waitForOne(hasText(PRACTICE))

            onNodeWithContentDescription(SETTINGS_ACTION_DESCRIPTION).performClick()
            waitForOne(hasText(SETTINGS_TITLE))

            onNodeWithText(SETTINGS_ADD_KEY).performClick()
            waitForOne(hasText(SAVE_KEY))
            onNodeWithContentDescription(KEY_BYOK_HELP_DESCRIPTION).performClick()
            waitForOne(hasText(BYOK_TITLE))
            onNodeWithText(BYOK_GOT_IT).performClick()
            waitForOne(hasText(SAVE_KEY))
            saveKey(TYPED_KEY)

            waitForOne(hasText(SETTINGS_TITLE))
        }

    @Test
    fun tappingHelpInSettings_opensInformationOnlyByokDialog() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(TYPED_KEY), onboardingDone = true)
            waitForOne(hasText(PRACTICE))

            onNodeWithContentDescription(SETTINGS_ACTION_DESCRIPTION).performClick()
            waitForOne(hasText(SETTINGS_TITLE))

            onNodeWithContentDescription(KEY_BYOK_HELP_DESCRIPTION).performClick()
            waitForOne(hasText(BYOK_TITLE))
            onNodeWithText(BYOK_ADD_KEY).assertDoesNotExist()
            onNodeWithText(BYOK_NOT_NOW).assertDoesNotExist()
            onNodeWithText(BYOK_GOT_IT).performClick()

            waitForOne(hasText(SETTINGS_TITLE))
        }

    @Test
    fun lueckentextTile_withAKey_opensTheSessionScreen() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(TYPED_KEY), onboardingDone = true)
            waitForOne(hasText(PRACTICE))

            startSession()

            waitForOne(hasText(OPEN_FAILED))
        }

    @Test
    fun lueckentextTile_opensActiveSession_showsSnackbarOnFailedTurn_andPopsBack() =
        runComposeUiTest {
            var navController: NavHostController? = null
            val opening =
                TutorReply(
                    text = "Fill in.",
                    pinned = "Hallo (1)___",
                    topic = "T",
                    targetWords = emptyList(),
                    items = (1..8).map { ReplyItem(it.toString(), Level.A1) },
                    grades = emptyList(),
                    words = emptyList(),
                    usage = TokenUsage(1, 1),
                )
            val openingGate = CompletableDeferred<Unit>()
            showApp(
                store = FakeApiKeyStore(TYPED_KEY),
                onboardingDone = true,
                sessionRepository = FakeSessionRepository(returnNullSnapshot = false),
                tutorProvider =
                    FakeTutorProvider(
                        queued = mutableListOf(Result.success(opening)),
                        onReply = { openingGate.await() },
                    ),
                onNavController = { navController = it },
            )
            waitForOne(hasText(PRACTICE))

            startSession()

            waitForOne(hasContentDescription("Starting your exercise…"))
            openingGate.complete(Unit)
            waitForOne(hasText("Fill in."))
            onNode(hasSetTextAction()).performTextInput("1: Welt")
            onNodeWithContentDescription("Send").performClick()
            waitForOne(hasText("No connection. Answer saved."))

            runOnIdle { navController?.popBackStack() }
            waitForOne(hasText(PRACTICE))
        }

    @Test
    fun checkKey_opensTheKeyScreen() =
        runComposeUiTest {
            val rejected = Result.failure<TutorReply>(TutorException(TutorError.InvalidKey))
            showApp(
                store = FakeApiKeyStore(TYPED_KEY),
                onboardingDone = true,
                sessionRepository = FakeSessionRepository(returnNullSnapshot = false),
                tutorProvider = FakeTutorProvider(queued = mutableListOf(rejected)),
            )
            waitForOne(hasText(PRACTICE))
            startSession()
            waitForOne(hasText("Check key"))

            onNodeWithText("Check key").performClick()

            waitForOne(hasText(MASKED_INITIAL_KEY, substring = true))
        }

    @Test
    fun saveFailure_showsTheSaveFailedSnackbar() =
        runComposeUiTest {
            val sessions = FakeSessionRepository(returnNullSnapshot = false)
            val opening =
                TutorReply(
                    text = "Fill in.",
                    pinned = "Hallo (1)___",
                    topic = "T",
                    targetWords = emptyList(),
                    items = (1..8).map { ReplyItem(it.toString(), Level.A1) },
                    grades = emptyList(),
                    words = emptyList(),
                    usage = TokenUsage(1, 1),
                )
            val graded =
                opening.copy(
                    text = "Done.",
                    pinned = "",
                    items = emptyList(),
                    grades =
                        (1..8).map { ReplyGrade(it.toString(), true, null, "a", "a", "why", null) },
                )
            showApp(
                store = FakeApiKeyStore(TYPED_KEY),
                onboardingDone = true,
                sessionRepository = sessions,
                tutorProvider =
                    FakeTutorProvider(
                        queued = mutableListOf(Result.success(opening), Result.success(graded)),
                    ),
            )
            waitForOne(hasText(PRACTICE))
            startSession()
            waitForOne(hasText("Fill in."))

            sessions.failApplyTutorTurn = true
            onNode(hasSetTextAction()).performTextInput("1: Welt")
            onNodeWithContentDescription("Send").performClick()

            waitForOne(hasText("Couldn't save the last result."))
        }

    /** Tile, then Start on the setup sheet. */
    protected fun ComposeUiTest.startSession() {
        onNodeWithText(LUECKENTEXT).performClick()
        waitForOne(hasText(SETUP_START))
        onNodeWithText(SETUP_START).performScrollTo().performClick()
    }

    @Test
    fun backFromASession_marksItLeft_andReturnsToPractice() =
        runComposeUiTest {
            val sessions = FakeSessionRepository(returnNullSnapshot = false)
            showApp(
                store = FakeApiKeyStore(TYPED_KEY),
                onboardingDone = true,
                sessionRepository = sessions,
            )
            waitForOne(hasText(PRACTICE))
            startSession()
            waitForOne(hasText(UNREACHABLE))

            onNodeWithContentDescription(SETTINGS_BACK_DESCRIPTION).performClick()

            waitForOne(hasText(PRACTICE))
            waitUntil(timeoutMillis = WAIT_TIMEOUT_MILLIS) { sessions.leftSessions == 1 }
        }

    @Test
    fun theSheetsChoices_reachTheNewSession() =
        runComposeUiTest {
            val sessions = FakeSessionRepository(returnNullSnapshot = true)
            val suggestions =
                FakeSuggestionRepository(Suggestions(listOf("Reisen"), listOf("Passiv")))
            showApp(
                store = FakeApiKeyStore(TYPED_KEY),
                onboardingDone = true,
                sessionRepository = sessions,
                suggestionRepository = suggestions,
            )
            waitForOne(hasText(PRACTICE))
            onNodeWithText(LUECKENTEXT).performClick()
            waitForOne(hasText(SETUP_START))

            listOf("B2", "10", "Mixed", "Passiv", "Reisen").forEach {
                onNodeWithText(it).performScrollTo().performClick()
            }
            // The second Custom chip belongs to the Topic row; Tutor picks clears Custom.
            onAllNodesWithText("Custom")[1].performScrollTo().performClick()
            onNode(hasSetTextAction()).performScrollTo().performTextInput("Berge")
            onAllNodesWithText("Tutor picks")[1].performScrollTo().performClick()
            onNodeWithText("Reisen").performScrollTo().performClick()
            onNodeWithText(SETUP_START).performScrollTo().performClick()

            waitUntil(timeoutMillis = WAIT_TIMEOUT_MILLIS) { sessions.createdOptions.size == 1 }
            assertEquals(
                SessionOptions(
                    levels = listOf(Level.B2),
                    itemCount = 10,
                    mode = PracticeMode.MIXED,
                    focus = "Passiv",
                    topic = "Reisen",
                ),
                sessions.createdOptions.single(),
            )
            waitForOne(hasText("B2 · 10 blanks · Mixed"))

            // Reopening after a session loads remembered choices and refreshed chips.
            onNodeWithContentDescription(SETTINGS_BACK_DESCRIPTION).performClick()
            waitForOne(hasText(PRACTICE))
            suggestions.stored = Suggestions(listOf("Sport"), listOf("Konjunktiv"))
            onNodeWithText(LUECKENTEXT).performClick()
            waitForOne(hasText(SETUP_START))
            onNodeWithText("B2").assertIsSelected()
            onNodeWithText("10").assertIsSelected()
            onNodeWithText("Mixed").assertIsSelected()
            onNodeWithText("Sport").assertExists()
            onNodeWithText("Konjunktiv").assertExists()
            onNodeWithText("A1").assertIsNotSelected()
        }

    @Test
    fun startingOverAnActiveSession_saysItWasSaved() =
        runComposeUiTest {
            val sessions = FakeSessionRepository(returnNullSnapshot = true)
            sessions.leftAnother = true
            showApp(
                store = FakeApiKeyStore(TYPED_KEY),
                onboardingDone = true,
                sessionRepository = sessions,
            )
            waitForOne(hasText(PRACTICE))

            startSession()

            waitForOne(hasText("Lückentext saved to Recent"))
        }

    @Test
    fun harderAndRepeat_replaceTheSession_withTheRightOptions() =
        runComposeUiTest {
            val sessions = FakeSessionRepository(returnNullSnapshot = false)
            finishASession(sessions, extraOpenings = 2)

            tapSummaryChip("Harder")
            waitUntil(timeoutMillis = WAIT_TIMEOUT_MILLIS) { sessions.createdOptions.size == 2 }
            assertEquals(true, sessions.createdOptions.last().harder)
            assertEquals(sessions.createdOptions.first().levels, sessions.createdOptions[1].levels)

            answerAll()
            tapSummaryChip("Repeat")
            waitUntil(timeoutMillis = WAIT_TIMEOUT_MILLIS) { sessions.createdOptions.size == 3 }
            assertEquals(sessions.createdOptions[1], sessions.createdOptions[2])

            onNodeWithContentDescription(SETTINGS_BACK_DESCRIPTION).performClick()
            waitForOne(hasText(PRACTICE))
        }

    @Test
    fun aSecondTapWhileTheScreenChanges_isIgnored() =
        runComposeUiTest {
            var navController: NavHostController? = null
            val sessions = FakeSessionRepository(returnNullSnapshot = false)
            finishASession(sessions, extraOpenings = 1, onNavController = { navController = it })

            runOnIdle {
                val navigation = checkNotNull(navController).sessionNavigation()
                val route =
                    SessionRoute("A1", 8, "STANDARD", focus = null, topic = null, harder = false)
                navigation.onRestart(route)
                navigation.onRestart(route)
                navigation.onBack()
                navigation.onNewTopic()
                navigation.onOtherExercise()
                navigation.onCheckKey()
            }
            waitUntil(timeoutMillis = WAIT_TIMEOUT_MILLIS) { sessions.createdOptions.size == 2 }
            waitForIdle()

            assertEquals(2, sessions.createdOptions.size)
            onNodeWithText(PRACTICE).assertDoesNotExist()
            onNodeWithText(SAVE_KEY).assertDoesNotExist()
            runOnIdle {
                val top = checkNotNull(navController).currentBackStackEntry?.destination
                assertEquals(top?.hasRoute<SessionRoute>(), true)
            }
        }

    @Test
    fun newTopic_returnsToPractice_withTheSheetOnTheTopicRow() =
        runComposeUiTest {
            var navController: NavHostController? = null
            finishASession(
                FakeSessionRepository(returnNullSnapshot = false),
                suggestionRepository = FakeSuggestionRepository(Suggestions(listOf("Reisen"), emptyList())),
                onNavController = { navController = it },
            )

            tapSummaryChip("New topic")

            waitForOne(hasText(SETUP_START))
            onNodeWithText("Reisen").assertIsDisplayed()
            runOnIdle {
                val saved = navController?.currentBackStackEntry?.savedStateHandle
                assertEquals("TOPIC", saved?.get<String>("luckentextSetup"))
            }
        }

    @Test
    fun otherExercise_returnsToPractice_withoutTheSheet() =
        runComposeUiTest {
            finishASession(FakeSessionRepository(returnNullSnapshot = false))

            tapSummaryChip("Other exercise")

            waitForOne(hasText(PRACTICE))
            onNodeWithText(SETUP_START).assertDoesNotExist()
        }

    /** Plays one whole session; each extra opening serves one later restart. */
    protected fun ComposeUiTest.finishASession(
        sessions: FakeSessionRepository,
        extraOpenings: Int = 0,
        suggestionRepository: SuggestionRepository = FakeSuggestionRepository(),
        onNavController: (NavHostController) -> Unit = {},
    ) {
        val opening =
            TutorReply(
                text = "Fill in.",
                pinned = "Hallo (1)___",
                topic = "T",
                targetWords = emptyList(),
                items = (1..8).map { ReplyItem(it.toString(), Level.A1) },
                grades = emptyList(),
                words = emptyList(),
                usage = TokenUsage(1, 1),
            )
        val graded =
            opening.copy(
                text = "Done.",
                pinned = "",
                items = emptyList(),
                grades =
                    (1..8).map { ReplyGrade(it.toString(), true, null, "a", "a", "why", null) },
            )
        // The nav fake keeps no grades, so every restart is served an opening and a grading.
        val replies = List(extraOpenings + 1) { listOf(opening, graded) }.flatten()
        showApp(
            store = FakeApiKeyStore(TYPED_KEY),
            onboardingDone = true,
            sessionRepository = sessions,
            suggestionRepository = suggestionRepository,
            tutorProvider =
                FakeTutorProvider(replies.map { Result.success(it) }.toMutableList()),
            onNavController = onNavController,
        )
        waitForOne(hasText(PRACTICE))
        startSession()
        answerAll()
    }

    private fun ComposeUiTest.answerAll() {
        waitForOne(hasText("Fill in."))
        onNode(hasSetTextAction()).performTextInput("1: a")
        onNodeWithContentDescription("Send").performClick()
        waitForOne(hasText("Done."))
    }

    protected fun ComposeUiTest.tapSummaryChip(label: String) {
        onNodeWithTag("session_message_list").performScrollToNode(hasText(label))
        onNodeWithText(label).performClick()
    }

    protected fun ComposeUiTest.waitForOne(matcher: SemanticsMatcher) =
        waitUntil(timeoutMillis = WAIT_TIMEOUT_MILLIS) {
            onAllNodes(matcher).fetchSemanticsNodes().size == 1
        }

    protected fun ComposeUiTest.saveKey(key: String) {
        onNode(hasSetTextAction()).performTextInput(key)
        onNodeWithText(SAVE_KEY).performClick()
    }

    protected fun ComposeUiTest.showApp(
        store: ApiKeyStore,
        onboardingDone: Boolean,
        settingsRepository: SettingsRepository = FakeSettingsRepository(onboardingDone),
        sessionRepository: SessionRepository = FakeSessionRepository(returnNullSnapshot = true),
        suggestionRepository: SuggestionRepository = FakeSuggestionRepository(),
        tutorProvider: TutorProvider = FakeTutorProvider(),
        onNavController: (NavHostController) -> Unit = {},
    ) {
        // An isolated Koin per test, closed afterwards: the feature modules are shared vals, so
        // an unclosed Koin would hand the next test the earlier test's singletons.
        val koin =
            koinApplication {
                modules(
                    module {
                        single<ApiKeyStore> { store }
                        single<SettingsRepository> { settingsRepository }
                    },
                    onboardingFeatureModule,
                    appModule,
                    practiceFeatureModule,
                    // Replaces the database and the tutor, which a host test cannot run.
                    module {
                        single<SessionRepository> { sessionRepository }
                        single<TutorProvider> { tutorProvider }
                        single<SuggestionRepository> { suggestionRepository }
                        single<TutorLanguageSource> { TutorLanguageSource { TutorLanguage.ENGLISH } }
                    },
                )
            }
        koinApp = koin
        setContent {
            KoinIsolatedContext(context = koin) {
                DeutschQuestTheme {
                    val navController = rememberNavController()
                    onNavController(navController)
                    AppNavHost(navController = navController)
                }
            }
        }
    }
}

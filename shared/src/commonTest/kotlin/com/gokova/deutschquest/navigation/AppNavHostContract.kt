package com.gokova.deutschquest.navigation

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.gokova.deutschquest.core.ai.domain.ReplyItem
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
import com.gokova.deutschquest.navigation.fake.FakeApiKeyStore
import com.gokova.deutschquest.navigation.fake.FakeSessionRepository
import com.gokova.deutschquest.navigation.fake.FakeSettingsRepository
import com.gokova.deutschquest.navigation.fake.FakeTutorProvider
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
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
private const val OPEN_FAILED = "Could not open the exercise."
private const val TYPED_KEY = "abc123-first-key-1111"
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
            onNodeWithText(LUECKENTEXT).performClick()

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

            onNodeWithText(LUECKENTEXT).performClick()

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

            onNodeWithText(LUECKENTEXT).performClick()

            waitForOne(hasContentDescription("Starting your exercise…"))
            openingGate.complete(Unit)
            waitForOne(hasText("Fill in."))
            onNode(hasSetTextAction()).performTextInput("1: Welt")
            onNodeWithContentDescription("Send").performClick()
            waitForOne(hasText("Something went wrong. Please try again."))

            runOnIdle { navController?.popBackStack() }
            waitForOne(hasText(PRACTICE))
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

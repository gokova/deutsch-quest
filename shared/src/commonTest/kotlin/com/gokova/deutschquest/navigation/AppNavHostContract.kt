package com.gokova.deutschquest.navigation

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.gokova.deutschquest.core.security.ApiKeyStore
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.di.appModule
import com.gokova.deutschquest.feature.onboarding.di.onboardingFeatureModule
import com.gokova.deutschquest.navigation.fake.FakeApiKeyStore
import org.koin.compose.KoinIsolatedContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNull

// The English texts below come from the features' values/strings.xml.
private const val SAVE_KEY = "Save key"
private const val KEY_ACTION = "Gemini key"
private const val PRACTICE = "Practice"
private const val SAVED_KEY_PREFIX = "Saved key"
private const val TYPED_KEY = "abc123-first-key-1111"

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
    fun emptyStore_opensTheKeyScreen() =
        runComposeUiTest {
            showApp(FakeApiKeyStore())

            waitForOne(hasText(SAVE_KEY))
            onNodeWithText(PRACTICE).assertDoesNotExist()
        }

    @Test
    fun savingTheFirstKey_opensPractice() =
        runComposeUiTest {
            var navController: NavHostController? = null
            showApp(FakeApiKeyStore()) { navController = it }
            waitForOne(hasText(SAVE_KEY))

            saveKey(TYPED_KEY)

            waitForOne(hasText(PRACTICE))
            onNodeWithText(SAVE_KEY).assertDoesNotExist()
            assertNull(navController?.previousBackStackEntry)
        }

    @Test
    fun storedKey_opensPractice() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(TYPED_KEY))

            waitForOne(hasText(PRACTICE))
            onNodeWithText(SAVE_KEY).assertDoesNotExist()
        }

    @Test
    fun keyAction_opensTheKeyScreenWithTheMaskedKey() =
        runComposeUiTest {
            showApp(FakeApiKeyStore(TYPED_KEY))
            waitForOne(hasText(PRACTICE))

            onNodeWithText(KEY_ACTION).performClick()

            waitForOne(hasText(SAVE_KEY))
            onNodeWithText("$SAVED_KEY_PREFIX: ••••••••1111").assertExists()
        }

    @Test
    fun savingFromPractice_returnsWithoutStackingScreens() =
        runComposeUiTest {
            var navController: NavHostController? = null
            showApp(FakeApiKeyStore(TYPED_KEY)) { navController = it }
            waitForOne(hasText(PRACTICE))
            onNodeWithText(KEY_ACTION).performClick()
            waitForOne(hasText(SAVE_KEY))

            saveKey("xyz789-second-key-2222")

            waitForOne(hasText(PRACTICE))
            assertNull(navController?.previousBackStackEntry)
        }

    @Test
    fun backFromKeyScreen_returnsToPracticeWithoutReplacingKey() =
        runComposeUiTest {
            var navController: NavHostController? = null
            showApp(FakeApiKeyStore(TYPED_KEY)) { navController = it }
            waitForOne(hasText(PRACTICE))
            onNodeWithText(KEY_ACTION).performClick()
            waitForOne(hasText(SAVE_KEY))

            runOnIdle { navController?.popBackStack() }

            waitForOne(hasText(PRACTICE))
            onNodeWithText(KEY_ACTION).performClick()
            waitForOne(hasText(SAVE_KEY))
            onNodeWithText("$SAVED_KEY_PREFIX: ••••••••1111").assertExists()
        }

    private fun ComposeUiTest.waitForOne(matcher: SemanticsMatcher) =
        waitUntil { onAllNodes(matcher).fetchSemanticsNodes().size == 1 }

    private fun ComposeUiTest.saveKey(key: String) {
        onNode(hasSetTextAction()).performTextInput(key)
        onNodeWithText(SAVE_KEY).performClick()
    }

    private fun ComposeUiTest.showApp(
        store: ApiKeyStore,
        onNavController: (NavHostController) -> Unit = {},
    ) {
        // An isolated Koin per test, closed afterwards: the feature modules are shared vals, so
        // an unclosed Koin would hand the next test the earlier test's singletons.
        val koin =
            koinApplication {
                modules(module { single<ApiKeyStore> { store } }, onboardingFeatureModule, appModule)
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

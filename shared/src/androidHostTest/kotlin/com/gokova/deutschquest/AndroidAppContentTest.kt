package com.gokova.deutschquest

import android.app.Activity
import android.app.UiModeManager
import android.view.View
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.core.view.WindowCompat
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.navigation.fake.FakeSettingsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.KoinIsolatedContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class AndroidAppContentTest : AppContentContract() {
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(sdk = [33], qualifiers = "night")
    @Test
    fun app_withSystemThemeInNightMode_rendersDarkBackgroundAndFollowsOverrides() =
        runComposeUiTest {
            val settings = FakeSettingsRepository(onboardingDone = true)
            val koin = isolatedAppKoin(settings)
            var capturedView: View? = null
            try {
                setContent {
                    capturedView = LocalView.current
                    KoinIsolatedContext(context = koin) {
                        App()
                    }
                }

                waitUntil(timeoutMillis = 5_000L) {
                    onAllNodes(hasText("Practice")).fetchSemanticsNodes().size == 1
                }
                val view = assertNotNull(capturedView)
                val window = (view.context as Activity).window
                assertEquals(Color(0xFF111214), onRoot().captureToImage().toPixelMap()[0, 0])
                assertFalse(WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars)

                runTest { settings.setTheme(ThemePreference.LIGHT) }
                waitForIdle()
                assertEquals(Color(0xFFF6F7F5), onRoot().captureToImage().toPixelMap()[0, 0])
                assertTrue(WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars)
                assertEquals(UiModeManager.MODE_NIGHT_NO, applicationNightMode(view))

                runTest { settings.setTheme(ThemePreference.SYSTEM) }
                waitForIdle()
                assertEquals(UiModeManager.MODE_NIGHT_AUTO, applicationNightMode(view))
            } finally {
                koin.close()
            }
        }

    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    @Config(sdk = [33], qualifiers = "notnight")
    @Test
    fun app_withSystemThemeInLightMode_rendersLightBackgroundAndFollowsDarkOverride() =
        runComposeUiTest {
            val settings = FakeSettingsRepository(onboardingDone = true)
            val koin = isolatedAppKoin(settings)
            var capturedView: View? = null
            try {
                setContent {
                    capturedView = LocalView.current
                    KoinIsolatedContext(context = koin) {
                        App()
                    }
                }

                waitUntil(timeoutMillis = 5_000L) {
                    onAllNodes(hasText("Practice")).fetchSemanticsNodes().size == 1
                }
                val view = assertNotNull(capturedView)
                val window = (view.context as Activity).window
                assertEquals(Color(0xFFF6F7F5), onRoot().captureToImage().toPixelMap()[0, 0])
                assertTrue(WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars)

                runTest { settings.setTheme(ThemePreference.DARK) }
                waitForIdle()
                assertEquals(Color(0xFF111214), onRoot().captureToImage().toPixelMap()[0, 0])
                assertFalse(WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars)
                assertEquals(UiModeManager.MODE_NIGHT_YES, applicationNightMode(view))
            } finally {
                koin.close()
            }
        }

    private fun applicationNightMode(view: View): Int =
        shadowOf(view.context.getSystemService(UiModeManager::class.java)).applicationNightMode
}

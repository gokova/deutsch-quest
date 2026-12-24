package com.gokova.deutschquest.feature.onboarding

import android.content.ActivityNotFoundException
import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Covers E01-REQ-27/28: the interface-language row (driven by [opensAppLocaleSettings]) is only
 * offered on Android 13 (Tiramisu) and above; below that, the OS has no per-app language screen
 * to open. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class AppLocaleSettingsTest {
    @Config(sdk = [33])
    @Test
    fun androidThirteenAndAbove_opensAppLocaleSettingsReturnsTrue() {
        assertTrue(opensAppLocaleSettings())
    }

    @Config(sdk = [32])
    @Test
    fun belowAndroidThirteen_opensAppLocaleSettingsReturnsFalse() {
        assertFalse(opensAppLocaleSettings())
    }

    @Config(sdk = [33])
    @Test
    fun rememberAppLocaleOpener_startsAppLocaleSettingsIntent() =
        runComposeUiTest {
            var packageName = ""
            var startedIntent: Intent? = null
            var opener: (() -> Unit)? = null
            setContent {
                val baseContext = LocalContext.current
                packageName = baseContext.packageName
                val capturingContext =
                    object : ContextWrapper(baseContext) {
                        override fun startActivity(intent: Intent?) {
                            startedIntent = intent
                        }
                    }
                CompositionLocalProvider(LocalContext provides capturingContext) {
                    opener = rememberAppLocaleOpener()
                }
            }

            opener?.invoke()

            val intent = assertNotNull(startedIntent)
            assertEquals(Settings.ACTION_APP_LOCALE_SETTINGS, intent.action)
            assertEquals("package:$packageName", intent.dataString)
        }

    @Config(sdk = [33])
    @Test
    fun rememberAppLocaleOpener_ignoresActivityNotFoundException() =
        runComposeUiTest {
            var opener: (() -> Unit)? = null
            setContent {
                val baseContext = LocalContext.current
                val failingContext =
                    object : ContextWrapper(baseContext) {
                        override fun startActivity(intent: Intent?) {
                            throw ActivityNotFoundException("no settings activity")
                        }
                    }
                CompositionLocalProvider(LocalContext provides failingContext) {
                    opener = rememberAppLocaleOpener()
                }
            }

            opener?.invoke()
        }

    @Config(sdk = [33])
    @Test
    fun rememberAppLocaleOpener_withNonActivityContext_addsNewTaskFlag() =
        runComposeUiTest {
            var startedIntent: Intent? = null
            var opener: (() -> Unit)? = null
            val appContext = RuntimeEnvironment.getApplication()
            val nonActivityWrapper =
                object : ContextWrapper(appContext) {
                    override fun startActivity(intent: Intent?) {
                        startedIntent = intent
                    }
                }
            setContent {
                CompositionLocalProvider(LocalContext provides nonActivityWrapper) {
                    opener = rememberAppLocaleOpener()
                }
            }

            opener?.invoke()

            val intent = assertNotNull(startedIntent)
            assertTrue((intent.flags and Intent.FLAG_ACTIVITY_NEW_TASK) != 0)
        }

    @Config(sdk = [33])
    @Test
    fun rememberAppLocaleOpener_ignoresSecurityException() =
        runComposeUiTest {
            var opener: (() -> Unit)? = null
            setContent {
                val baseContext = LocalContext.current
                val failingContext =
                    object : ContextWrapper(baseContext) {
                        override fun startActivity(intent: Intent?) {
                            throw SecurityException("permission denied")
                        }
                    }
                CompositionLocalProvider(LocalContext provides failingContext) {
                    opener = rememberAppLocaleOpener()
                }
            }

            opener?.invoke()
        }
}

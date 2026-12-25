package com.gokova.deutschquest.feature.onboarding.presentation

import android.content.ContextWrapper
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class AndroidSettingsContentTest : SettingsContentContract() {
    @Config(sdk = [33])
    @Test
    fun clickingInterfaceLanguageRow_launchesOsAppLocaleSettings() =
        runComposeUiTest {
            var startedIntent: Intent? = null
            setContent {
                val baseContext = LocalContext.current
                val capturingContext =
                    object : ContextWrapper(baseContext) {
                        override fun startActivity(intent: Intent?) {
                            startedIntent = intent
                        }
                    }
                CompositionLocalProvider(LocalContext provides capturingContext) {
                    DeutschQuestTheme {
                        SettingsContent(
                            uiState = SettingsUiState(showsInterfaceLanguageRow = true),
                            actions = SettingsActions(),
                        )
                    }
                }
            }

            onNodeWithTag(SETTINGS_INTERFACE_LANGUAGE_ROW_TAG).performScrollTo().performClick()

            val intent = assertNotNull(startedIntent)
            assertEquals(Settings.ACTION_APP_LOCALE_SETTINGS, intent.action)
        }
}

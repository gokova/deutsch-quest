package com.gokova.deutschquest.feature.onboarding

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import platform.Foundation.NSURL
import platform.UIKit.UIApplicationOpenSettingsURLString
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class IosAppLocaleSettingsTest {
    @Test
    fun opensAppLocaleSettingsReturnsTrue() {
        assertTrue(opensAppLocaleSettings())
    }

    @Test
    fun rememberAppLocaleOpener_composesWithValidSettingsUrl() =
        runComposeUiTest {
            var opener: (() -> Unit)? = null
            setContent {
                opener = rememberAppLocaleOpener()
            }

            assertNotNull(opener)
            assertNotNull(NSURL.URLWithString(UIApplicationOpenSettingsURLString))
        }
}

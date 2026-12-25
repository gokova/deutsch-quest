package com.gokova.deutschquest.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString

actual fun opensAppLocaleSettings(): Boolean = true

@Composable
actual fun rememberAppLocaleOpener(): () -> Unit =
    remember {
        {
            NSURL.URLWithString(UIApplicationOpenSettingsURLString)?.let { url ->
                UIApplication.sharedApplication.openURL(url, emptyMap<Any?, Any?>(), null)
            }
        }
    }

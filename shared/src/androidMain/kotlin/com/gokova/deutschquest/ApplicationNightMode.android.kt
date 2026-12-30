package com.gokova.deutschquest

import android.app.UiModeManager
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference

@Composable
internal actual fun ApplicationNightMode(preference: ThemePreference) {
    // Older versions cannot set this for one app; their start window follows the phone.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val context = LocalContext.current
    LaunchedEffect(preference) {
        val mode =
            when (preference) {
                ThemePreference.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
                ThemePreference.DARK -> UiModeManager.MODE_NIGHT_YES
                ThemePreference.LIGHT -> UiModeManager.MODE_NIGHT_NO
            }
        context.getSystemService(UiModeManager::class.java).setApplicationNightMode(mode)
    }
}

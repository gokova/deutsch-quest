package com.gokova.deutschquest

import androidx.compose.runtime.Composable
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference

/** Tells the system the app's theme, so the window it draws before Compose matches. */
@Composable
internal expect fun ApplicationNightMode(preference: ThemePreference)

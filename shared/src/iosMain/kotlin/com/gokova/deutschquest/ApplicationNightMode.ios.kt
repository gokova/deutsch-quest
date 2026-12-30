package com.gokova.deutschquest

import androidx.compose.runtime.Composable
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference

/** iOS draws its launch screen before the app runs, so there is nothing to set. */
@Composable
internal actual fun ApplicationNightMode(preference: ThemePreference) = Unit

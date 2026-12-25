package com.gokova.deutschquest.feature.onboarding

import androidx.compose.runtime.Composable

/**
 * Whether Settings should show the interface-language row. Android 13+ and iOS let the app open
 * the OS's own per-app-language screen; below Android 13 there is no such screen, so the row is
 * hidden and the app follows the phone's language (AD-20, E01-REQ-27/28).
 */
expect fun opensAppLocaleSettings(): Boolean

/** A click handler that opens the OS per-app-language screen for this app. */
@Composable
expect fun rememberAppLocaleOpener(): () -> Unit

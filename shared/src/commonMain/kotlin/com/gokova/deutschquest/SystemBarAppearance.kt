package com.gokova.deutschquest

import androidx.compose.runtime.Composable

/** Keeps status and navigation bar icon polarity aligned with the app's resolved [darkTheme]. */
@Composable
internal expect fun SystemBarAppearance(darkTheme: Boolean)

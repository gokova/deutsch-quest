package com.gokova.deutschquest

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.navigation.AppNavHost
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App(themeViewModel: ThemeViewModel = koinViewModel()) {
    val uiState by themeViewModel.uiState.collectAsStateWithLifecycle()
    val followSystem = isSystemInDarkTheme()

    when (val state = uiState) {
        ThemeUiState.Loading -> {
            SystemBarAppearance(darkTheme = followSystem)
            AppContent(darkTheme = followSystem) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
            }
        }
        is ThemeUiState.Ready -> {
            val darkTheme =
                when (state.preference) {
                    ThemePreference.SYSTEM -> followSystem
                    ThemePreference.DARK -> true
                    ThemePreference.LIGHT -> false
                }
            ApplicationNightMode(state.preference)
            SystemBarAppearance(darkTheme = darkTheme)
            AppContent(darkTheme = darkTheme) {
                AppNavHost()
            }
        }
    }
}

@Composable
fun AppContent(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    DeutschQuestTheme(darkTheme = darkTheme) {
        // Android keeps the start window's colour after a theme change; cover it between screens.
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            content()
        }
    }
}

@Preview
@Composable
private fun AppContentDarkPreview() {
    AppContent(darkTheme = true) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
    }
}

@Preview
@Composable
private fun AppContentLightPreview() {
    AppContent(darkTheme = false) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
    }
}

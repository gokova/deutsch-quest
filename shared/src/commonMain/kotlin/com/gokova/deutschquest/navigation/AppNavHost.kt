package com.gokova.deutschquest.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gokova.deutschquest.feature.onboarding.navigation.ApiKeyRoute
import com.gokova.deutschquest.feature.onboarding.navigation.apiKeyDestination
import com.gokova.deutschquest.feature.practice.navigation.PracticeRoute
import com.gokova.deutschquest.feature.practice.navigation.SessionRoute
import com.gokova.deutschquest.feature.practice.navigation.sessionDestination
import com.gokova.deutschquest.feature.practice.presentation.PracticeScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startViewModel: StartViewModel = koinViewModel(),
) {
    val start by startViewModel.uiState.collectAsStateWithLifecycle()

    when (val state = start) {
        StartUiState.Loading ->
            // Draw only the background until the start screen is known, so the wrong screen
            // never flashes.
            Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        is StartUiState.Ready ->
            NavHost(
                navController = navController,
                startDestination = if (state.needsKey) ApiKeyRoute else PracticeRoute,
                modifier = modifier,
            ) {
                apiKeyDestination(onKeySaved = navController::openPracticeAfterKeySaved)
                composable<PracticeRoute> {
                    PracticeScreen(
                        onOpenKey = {
                            navController.navigate(
                                ApiKeyRoute,
                            ) { launchSingleTop = true }
                        },
                        onStartLueckentext = {
                            navController.navigate(SessionRoute) {
                                launchSingleTop =
                                    true
                            }
                        },
                    )
                }
                sessionDestination()
            }
    }
}

/**
 * After a save, go back to Practice when the key screen was opened from there; on first launch
 * there is no Practice below it, so replace the key screen with Practice.
 */
private fun NavHostController.openPracticeAfterKeySaved() {
    if (!popBackStack(PracticeRoute, inclusive = false)) {
        navigate(PracticeRoute) {
            popUpTo(ApiKeyRoute) { inclusive = true }
            launchSingleTop = true
        }
    }
}

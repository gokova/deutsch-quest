package com.gokova.deutschquest.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gokova.deutschquest.feature.onboarding.navigation.ApiKeyRoute
import com.gokova.deutschquest.feature.onboarding.navigation.OnboardingDoneRoute
import com.gokova.deutschquest.feature.onboarding.navigation.OnboardingGraphRoute
import com.gokova.deutschquest.feature.onboarding.navigation.SettingsRoute
import com.gokova.deutschquest.feature.onboarding.navigation.apiKeyDestination
import com.gokova.deutschquest.feature.onboarding.navigation.onboardingDestination
import com.gokova.deutschquest.feature.onboarding.navigation.settingsDestination
import com.gokova.deutschquest.feature.onboarding.presentation.ByokDialog
import com.gokova.deutschquest.feature.practice.navigation.PracticeRoute
import com.gokova.deutschquest.feature.practice.navigation.SessionRoute
import com.gokova.deutschquest.feature.practice.navigation.sessionDestination
import com.gokova.deutschquest.feature.practice.presentation.PracticeScreen
import org.koin.compose.viewmodel.koinViewModel

/** Which of the dialog's 3 entry points (Skip, the (?) help button, a keyless Practice tile)
 * opened it, since each needs different buttons and a different outcome on "Add key"/"Not now"
 * (E01-REQ-21/22/23). */
private enum class ByokOrigin {
    /** The (?) help button: information-only, a single neutral button that just dismisses. */
    Help,

    /** A keyless Practice tile tap: "Add key" opens the key screen. */
    PracticeTile,

    /** Skip on the onboarding key step: "Not now" must still finish onboarding without a key. */
    OnboardingSkip,
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startViewModel: StartViewModel = koinViewModel(),
) {
    val start by startViewModel.uiState.collectAsStateWithLifecycle()
    // Hoisted and saved as a String name so the dialog survives configuration changes on all KMP
    // targets and its modal depth never stacks another dialog/sheet on top of it.
    var byokOriginName by rememberSaveable { mutableStateOf<String?>(null) }
    val byokOrigin =
        byokOriginName?.let { name -> ByokOrigin.entries.firstOrNull { it.name == name } }

    when (val state = start) {
        StartUiState.Loading ->
            // Draw only the background until the start screen is known, so the wrong screen
            // never flashes.
            Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        is StartUiState.Ready -> {
            val startDestination =
                if (state.needsOnboarding) OnboardingGraphRoute else PracticeRoute
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = modifier,
            ) {
                onboardingDestination(
                    navController = navController,
                    onFinished = { navController.openPracticeAfterOnboarding() },
                    onShowByok = { byokOriginName = ByokOrigin.Help.name },
                    onSkip = { byokOriginName = ByokOrigin.OnboardingSkip.name },
                )
                composable<PracticeRoute> {
                    PracticeDestinationContent(navController) {
                        byokOriginName = ByokOrigin.PracticeTile.name
                    }
                }
                settingsDestination(
                    onBack = { navController.popBackStack<SettingsRoute>(inclusive = true) },
                    onReplaceKey = {
                        navController.navigate(ApiKeyRoute) { launchSingleTop = true }
                    },
                    onShowByok = { byokOriginName = ByokOrigin.Help.name },
                )
                apiKeyDestination(
                    onKeySaved = { navController.popBackStack<ApiKeyRoute>(inclusive = true) },
                    onShowByok = { byokOriginName = ByokOrigin.Help.name },
                )
                sessionDestination()
            }

            byokOrigin?.let { origin ->
                ByokDialogOverlay(
                    navController = navController,
                    origin = origin,
                    onDismissed = { byokOriginName = null },
                )
            }
        }
    }
}

@Composable
private fun PracticeDestinationContent(
    navController: NavHostController,
    onNoKeyTileTap: () -> Unit,
) {
    val gateViewModel: PracticeGateViewModel = koinViewModel()
    val gate by gateViewModel.uiState.collectAsStateWithLifecycle()
    val ready = gate as? PracticeGateUiState.Ready
    PracticeScreen(
        hasKey = ready?.hasKey ?: false,
        onOpenSettings = { navController.navigate(SettingsRoute) { launchSingleTop = true } },
        onStartLueckentext = {
            if (ready != null) {
                navController.navigate(SessionRoute) { launchSingleTop = true }
            }
        },
        onNoKeyTileTap = {
            if (ready != null) onNoKeyTileTap()
        },
    )
}

@Composable
private fun ByokDialogOverlay(
    navController: NavHostController,
    origin: ByokOrigin,
    onDismissed: () -> Unit,
) {
    // Outside tap/back must only ever close the dialog, never navigate (E01-REQ pass 5): only
    // an explicit "Not now" tap below may finish onboarding without a key. The (?) help button
    // (ByokOrigin.Help) wants neither action button, so it gets the information-only dialog.
    val onAddKey: (() -> Unit)? =
        when (origin) {
            ByokOrigin.Help -> null
            ByokOrigin.PracticeTile -> {
                { onDismissed(); navController.navigate(ApiKeyRoute) { launchSingleTop = true } }
            }
            ByokOrigin.OnboardingSkip -> onDismissed
        }
    val onNotNow: (() -> Unit)? =
        when (origin) {
            ByokOrigin.Help -> null
            ByokOrigin.PracticeTile -> onDismissed
            ByokOrigin.OnboardingSkip -> {
                {
                    onDismissed()
                    navController.navigate(OnboardingDoneRoute) { launchSingleTop = true }
                }
            }
        }
    ByokDialog(onDismissRequest = onDismissed, onAddKey = onAddKey, onNotNow = onNotNow)
}

/**
 * After onboarding finishes, there is no Practice below it on the back stack, so replace the
 * whole onboarding graph with Practice.
 */
private fun NavHostController.openPracticeAfterOnboarding() {
    navigate(PracticeRoute) {
        popUpTo(OnboardingGraphRoute) { inclusive = true }
        launchSingleTop = true
    }
}

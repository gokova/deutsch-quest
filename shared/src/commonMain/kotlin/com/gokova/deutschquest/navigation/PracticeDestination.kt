package com.gokova.deutschquest.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import com.gokova.deutschquest.feature.onboarding.navigation.ApiKeyRoute
import com.gokova.deutschquest.feature.onboarding.navigation.SettingsRoute
import com.gokova.deutschquest.feature.practice.navigation.LueckentextSetupSheet
import com.gokova.deutschquest.feature.practice.navigation.SessionNavigation
import com.gokova.deutschquest.feature.practice.navigation.SessionRoute
import com.gokova.deutschquest.feature.practice.presentation.PracticeScreen
import org.koin.compose.viewmodel.koinViewModel

/** Saved on the Practice entry: whether the setup sheet is open, and on which row. */
private const val SETUP_KEY = "luckentextSetup"
private const val SETUP_OPEN = "OPEN"
private const val SETUP_ON_TOPIC = "TOPIC"

@Composable
internal fun PracticeDestinationContent(
    navController: NavHostController,
    savedStateHandle: SavedStateHandle,
    onNoKeyTileTap: () -> Unit,
) {
    val gateViewModel: PracticeGateViewModel = koinViewModel()
    val gate by gateViewModel.uiState.collectAsStateWithLifecycle()
    val ready = gate as? PracticeGateUiState.Ready
    val setup by savedStateHandle
        .getStateFlow<String?>(SETUP_KEY, null)
        .collectAsStateWithLifecycle()
    PracticeScreen(
        hasKey = ready?.hasKey ?: false,
        onOpenSettings = { navController.navigate(SettingsRoute) { launchSingleTop = true } },
        onStartLueckentext = {
            if (ready != null) savedStateHandle[SETUP_KEY] = SETUP_OPEN
        },
        onNoKeyTileTap = {
            if (ready != null) onNoKeyTileTap()
        },
    )
    if (setup != null) {
        LueckentextSetupSheet(
            showTopicRow = setup == SETUP_ON_TOPIC,
            onStart = { route ->
                savedStateHandle[SETUP_KEY] = null
                navController.navigate(route) { launchSingleTop = true }
            },
            onDismiss = { savedStateHandle[SETUP_KEY] = null },
        )
    }
}

/** Where the session screen leads, seen from the app's back stack. */
internal fun NavHostController.sessionNavigation(): SessionNavigation {
    // While one screen change runs, the entry on top is not resumed yet: a second tap then would
    // pop the restarted session or start another one.
    fun <T> fromResumedSession(action: (T) -> Unit): (T) -> Unit =
        { value ->
            val entry = currentBackStackEntry
            val resumed = entry?.lifecycle?.currentState == Lifecycle.State.RESUMED
            if (resumed && entry.destination.hasRoute<SessionRoute>()) action(value)
        }

    fun fromResumedSession(action: () -> Unit): () -> Unit {
        val guarded = fromResumedSession<Unit> { action() }
        return { guarded(Unit) }
    }

    fun leave() {
        popBackStack<SessionRoute>(inclusive = true)
    }
    return SessionNavigation(
        onBack = fromResumedSession(::leave),
        onRestart =
            fromResumedSession { route ->
                navigate(route) { popUpTo<SessionRoute> { inclusive = true } }
            },
        onNewTopic =
            fromResumedSession {
                previousBackStackEntry?.savedStateHandle?.set(SETUP_KEY, SETUP_ON_TOPIC)
                leave()
            },
        onOtherExercise = fromResumedSession(::leave),
        onCheckKey = fromResumedSession { navigate(ApiKeyRoute) { launchSingleTop = true } },
    )
}

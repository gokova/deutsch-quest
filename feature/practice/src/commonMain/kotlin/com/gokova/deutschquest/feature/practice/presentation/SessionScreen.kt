package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.feature.practice.navigation.SessionNavigation
import com.gokova.deutschquest.feature.practice.navigation.toRoute
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.practice_luckentext_tile
import com.gokova.deutschquest.feature.practice.generated.resources.session_save_failed
import com.gokova.deutschquest.feature.practice.generated.resources.session_saved_to_recent
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The Lückentext session screen; stateful. [SessionContent] is the stateless, testable body. */
@Composable
internal fun SessionScreen(
    options: SessionOptions,
    navigation: SessionNavigation,
    modifier: Modifier = Modifier,
    viewModel: SessionViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.start(options) }
    SessionSnackbars(viewModel.events, snackbarHostState)

    val actions =
        remember(viewModel, options, navigation) {
            SessionActions(
                onSend = viewModel::onSend,
                onRetry = viewModel::onRetry,
                onCheckKey = navigation.onCheckKey,
                keepPractising =
                    KeepPractisingActions(
                        onRepeat = { navigation.onRestart(options.toRoute()) },
                        onHarder = {
                            navigation.onRestart(options.copy(harder = true).toRoute())
                        },
                        onNewTopic = navigation.onNewTopic,
                        onOtherExercise = navigation.onOtherExercise,
                    ),
            )
        }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { SessionHeader(options = options, onBack = navigation.onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        // Consumed, so the keyboard inset does not add the navigation bar a second time.
        val contentModifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
        SessionContent(uiState = uiState, actions = actions, modifier = contentModifier)
    }
}

@Composable
private fun SessionSnackbars(
    events: Flow<SessionUiEvent>,
    hostState: SnackbarHostState,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val saveFailed = stringResource(Res.string.session_save_failed)
    val saved =
        stringResource(
            Res.string.session_saved_to_recent,
            stringResource(Res.string.practice_luckentext_tile),
        )
    LaunchedEffect(events, lifecycleOwner, saveFailed, saved) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            events.collect { event ->
                val message =
                    when (event) {
                        SessionUiEvent.ShowSaveFailed -> saveFailed
                        SessionUiEvent.ShowSavedToRecent -> saved
                    }
                hostState.showSnackbar(message)
            }
        }
    }
}

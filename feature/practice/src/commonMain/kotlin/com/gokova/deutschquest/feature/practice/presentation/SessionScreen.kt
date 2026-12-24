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
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.session_generic_failure
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The Lückentext session screen; stateful. [SessionContent] is the stateless, testable body. */
@Composable
internal fun SessionScreen(
    modifier: Modifier = Modifier,
    viewModel: SessionViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val genericFailureMessage = stringResource(Res.string.session_generic_failure)

    LaunchedEffect(Unit) { viewModel.start() }

    LaunchedEffect(viewModel.events, lifecycleOwner, genericFailureMessage) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    SessionUiEvent.ShowGenericFailure ->
                        snackbarHostState.showSnackbar(
                            genericFailureMessage,
                        )
                }
            }
        }
    }

    val actions =
        remember(viewModel) {
            SessionActions(onSend = viewModel::onSend, onRetryOpen = viewModel::onRetryOpen)
        }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        // Consumed, so the keyboard inset does not add the navigation bar a second time.
        val contentModifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
        SessionContent(uiState = uiState, actions = actions, modifier = contentModifier)
    }
}

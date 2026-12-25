package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import org.koin.compose.viewmodel.koinViewModel

/**
 * The key screen: shows the masked stored key and takes a new one. Stateful; other modules
 * reach it through [com.gokova.deutschquest.feature.onboarding.navigation.apiKeyDestination].
 */
@Composable
internal fun ApiKeyScreen(
    onKeySaved: () -> Unit,
    navActions: ApiKeyNavActions = ApiKeyNavActions(),
    modifier: Modifier = Modifier,
    viewModel: ApiKeyViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val latestOnKeySaved by rememberUpdatedState(onKeySaved)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel.events, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    ApiKeyUiEvent.KeySaved -> latestOnKeySaved()
                }
            }
        }
    }

    val actions =
        remember(viewModel) {
            ApiKeyActions(
                onInputChange = viewModel::onInputChange,
                onSave = viewModel::onSave,
            )
        }

    ApiKeyContent(
        uiState = uiState,
        actions = actions,
        navActions = navActions,
        modifier = modifier,
    )
}

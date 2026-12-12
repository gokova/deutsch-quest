package com.gokova.deutschquest.feature.template.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.template.generated.resources.Res
import com.gokova.deutschquest.feature.template.generated.resources.counter_description
import com.gokova.deutschquest.feature.template.generated.resources.counter_title
import com.gokova.deutschquest.feature.template.presentation.components.CounterControls
import com.gokova.deutschquest.feature.template.presentation.components.CounterDisplayCard
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TemplateCounterScreen(
    modifier: Modifier = Modifier,
    viewModel: TemplateCounterViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.events) {
        viewModel.events.collect { event ->
            when (event) {
                is TemplateCounterUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    val actions =
        remember(viewModel) {
            TemplateCounterActions(
                onIncrement = viewModel::onIncrement,
                onDecrement = viewModel::onDecrement,
                onReset = viewModel::onReset,
            )
        }

    TemplateCounterContent(
        uiState = uiState,
        actions = actions,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

@Composable
fun TemplateCounterContent(
    uiState: TemplateCounterUiState,
    actions: TemplateCounterActions,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(MaterialTheme.spacing.screenHorizontal),
            contentAlignment = Alignment.Center,
        ) {
            when (uiState) {
                is TemplateCounterUiState.Loading -> {
                    CircularProgressIndicator()
                }
                is TemplateCounterUiState.Error -> {
                    Text(
                        text = uiState.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                is TemplateCounterUiState.Content -> {
                    CounterSection(
                        uiState = uiState,
                        actions = actions,
                    )
                }
            }
        }
    }
}

@Composable
private fun CounterSection(
    uiState: TemplateCounterUiState.Content,
    actions: TemplateCounterActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
    ) {
        Text(
            text = stringResource(Res.string.counter_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(Res.string.counter_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CounterDisplayCard(count = uiState.count)
        CounterControls(
            actions = actions,
            isResetEnabled = uiState.isResetEnabled,
        )
    }
}

@Preview
@Composable
private fun TemplateCounterContentPreview() {
    DeutschQuestTheme {
        TemplateCounterContent(
            uiState = TemplateCounterUiState.Content(count = 5),
            actions = TemplateCounterActions(),
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

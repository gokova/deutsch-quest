package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.gokova.deutschquest.core.ui.component.GoButton
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.onboarding.generated.resources.Res
import com.gokova.deutschquest.feature.onboarding.generated.resources.onboarding_done_action
import com.gokova.deutschquest.feature.onboarding.generated.resources.onboarding_done_description
import com.gokova.deutschquest.feature.onboarding.generated.resources.onboarding_done_save_failed
import com.gokova.deutschquest.feature.onboarding.generated.resources.onboarding_done_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

internal const val ONBOARDING_DONE_TAG = "onboarding_done"
internal const val ONBOARDING_DONE_ERROR_TAG = "onboarding_done_error"

/** Onboarding step 3: Done writes the onboarding-done flag, then [onFinished] opens Practice. */
@Composable
internal fun OnboardingDoneScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingDoneViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val latestOnFinished by rememberUpdatedState(onFinished)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel.events, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { latestOnFinished() }
        }
    }

    OnboardingDoneContent(
        uiState = uiState,
        onDoneTapped = viewModel::onDoneTapped,
        modifier = modifier,
    )
}

@Composable
fun OnboardingDoneContent(
    uiState: OnboardingDoneUiState,
    onDoneTapped: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MaterialTheme.spacing.screenHorizontal)
                    .padding(
                        top = MaterialTheme.spacing.extraLarge,
                        bottom = MaterialTheme.spacing.large,
                    ),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            Text(
                text = stringResource(Res.string.onboarding_done_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(Res.string.onboarding_done_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (uiState.saveFailed) {
                Text(
                    text = stringResource(Res.string.onboarding_done_save_failed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag(ONBOARDING_DONE_ERROR_TAG),
                )
            }
            GoButton(
                text = stringResource(Res.string.onboarding_done_action),
                onClick = onDoneTapped,
                enabled = !uiState.isSaving,
                modifier = Modifier.fillMaxWidth().testTag(ONBOARDING_DONE_TAG),
            )
        }
    }
}

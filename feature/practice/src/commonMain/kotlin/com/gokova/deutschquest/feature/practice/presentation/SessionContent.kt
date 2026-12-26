package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import com.gokova.deutschquest.core.ui.component.GoButton
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.session_open_failed
import com.gokova.deutschquest.feature.practice.generated.resources.session_opening
import com.gokova.deutschquest.feature.practice.generated.resources.session_retry
import org.jetbrains.compose.resources.stringResource

internal const val SESSION_OPENING_TAG = "session_opening"
internal const val SESSION_OPEN_FAILED_TAG = "session_open_failed"
internal const val SESSION_RETRY_TAG = "session_retry"

/** The session screen's stateless body; previews and tests render this, never the ViewModel. */
@Composable
fun SessionContent(
    uiState: SessionUiState,
    actions: SessionActions,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            SessionUiState.Opening -> OpeningContent()
            SessionUiState.OpenFailed -> OpenFailedContent(onRetry = actions.onRetryOpen)
            is SessionUiState.Content -> SessionBody(state = uiState, actions = actions)
        }
    }
}

@Composable
private fun OpeningContent() {
    TypingBubble(
        description = stringResource(Res.string.session_opening),
        modifier =
            Modifier
                .padding(MaterialTheme.spacing.screenHorizontal)
                .testTag(SESSION_OPENING_TAG),
    )
}

@Composable
private fun OpenFailedContent(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(MaterialTheme.spacing.screenHorizontal),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.session_open_failed),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag(SESSION_OPEN_FAILED_TAG),
        )
        GoButton(
            text = stringResource(Res.string.session_retry),
            onClick = onRetry,
            modifier =
                Modifier
                    .padding(
                        top = MaterialTheme.spacing.medium,
                    ).testTag(SESSION_RETRY_TAG),
        )
    }
}

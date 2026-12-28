package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.session_opening
import org.jetbrains.compose.resources.stringResource

internal const val SESSION_OPENING_TAG = "session_opening"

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
            is SessionUiState.OpenFailed ->
                FailureNotice(
                    failure = uiState.failure,
                    opening = true,
                    actions = actions,
                    modifier =
                        Modifier
                            .align(Alignment.Center)
                            .padding(MaterialTheme.spacing.screenHorizontal),
                )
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

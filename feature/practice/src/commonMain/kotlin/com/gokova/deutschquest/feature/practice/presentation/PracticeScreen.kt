package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.practice_key_action
import com.gokova.deutschquest.feature.practice.generated.resources.practice_title
import org.jetbrains.compose.resources.stringResource

internal const val PRACTICE_KEY_ACTION_TAG = "practice_key_action"

/** The Practice start screen. For now it only offers the way back to the key screen. */
@Composable
fun PracticeScreen(
    onOpenKey: () -> Unit,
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
                    .padding(horizontal = MaterialTheme.spacing.screenHorizontal)
                    .padding(top = MaterialTheme.spacing.extraLarge),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            Text(
                text = stringResource(Res.string.practice_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            TextButton(
                onClick = onOpenKey,
                modifier =
                    Modifier
                        .heightIn(min = MaterialTheme.spacing.minTouchTarget)
                        .testTag(PRACTICE_KEY_ACTION_TAG),
            ) {
                Text(
                    text = stringResource(Res.string.practice_key_action),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

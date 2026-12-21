package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.gokova.deutschquest.core.ui.component.GoButton
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.onboarding.generated.resources.Res
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_description
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_field_label
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_save
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_save_failed
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_saved_label
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_title
import org.jetbrains.compose.resources.stringResource

internal const val KEY_FIELD_TAG = "key_field"
internal const val KEY_SAVE_TAG = "key_save"
internal const val KEY_MASKED_TAG = "key_masked"
internal const val KEY_ERROR_TAG = "key_error"

@Composable
fun ApiKeyContent(
    uiState: ApiKeyUiState,
    actions: ApiKeyActions,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = MaterialTheme.spacing.screenHorizontal),
        ) {
            when (uiState) {
                ApiKeyUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is ApiKeyUiState.Content -> ApiKeyForm(uiState, actions)
            }
        }
    }
}

@Composable
private fun ApiKeyForm(
    state: ApiKeyUiState.Content,
    actions: ApiKeyActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(top = MaterialTheme.spacing.extraLarge),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        Text(
            text = stringResource(Res.string.key_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(Res.string.key_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        state.maskedKey?.let { masked ->
            Text(
                text = stringResource(Res.string.key_saved_label, masked),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag(KEY_MASKED_TAG),
            )
        }
        ApiKeyField(state = state, actions = actions)
        if (state.saveFailed) {
            Text(
                text = stringResource(Res.string.key_save_failed),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag(KEY_ERROR_TAG),
            )
        }
        GoButton(
            text = stringResource(Res.string.key_save),
            onClick = actions.onSave,
            enabled = state.canSave,
            modifier = Modifier.fillMaxWidth().testTag(KEY_SAVE_TAG),
        )
    }
}

@Composable
private fun ApiKeyField(
    state: ApiKeyUiState.Content,
    actions: ApiKeyActions,
) {
    OutlinedTextField(
        value = state.input,
        onValueChange = actions.onInputChange,
        label = { Text(stringResource(Res.string.key_field_label)) },
        isError = state.saveFailed,
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Password,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done,
            ),
        keyboardActions = KeyboardActions(onDone = { if (state.canSave) actions.onSave() }),
        modifier = Modifier.fillMaxWidth().testTag(KEY_FIELD_TAG),
    )
}

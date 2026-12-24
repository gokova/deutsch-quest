package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_byok_help
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_continue
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_description
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_field_label
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_save
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_save_failed
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_saved_label
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_skip
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_title
import org.jetbrains.compose.resources.stringResource

internal const val KEY_FIELD_TAG = "key_field"
internal const val KEY_SAVE_TAG = "key_save"
internal const val KEY_MASKED_TAG = "key_masked"
internal const val KEY_ERROR_TAG = "key_error"
internal const val KEY_SKIP_TAG = "key_skip"
internal const val KEY_BYOK_HELP_TAG = "key_byok_help"
internal const val KEY_CONTINUE_TAG = "key_continue"

@Composable
fun ApiKeyContent(
    uiState: ApiKeyUiState,
    actions: ApiKeyActions,
    navActions: ApiKeyNavActions = ApiKeyNavActions(),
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
                is ApiKeyUiState.Content -> ApiKeyForm(uiState, actions, navActions)
            }
        }
    }
}

@Composable
private fun ApiKeyForm(
    state: ApiKeyUiState.Content,
    actions: ApiKeyActions,
    navActions: ApiKeyNavActions,
    modifier: Modifier = Modifier,
) {
    val onSkip = navActions.onSkip
    val onShowByok = navActions.onShowByok
    val onContinueWithExistingKey = navActions.onContinueWithExistingKey
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(
                    top = MaterialTheme.spacing.extraLarge,
                    bottom = MaterialTheme.spacing.large,
                ),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        ApiKeyTitleRow(onShowByok)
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
        // A key is already stored (e.g. from a previous install) and the input is untouched:
        // show a single "Next" button to continue without re-entry, switching to "Save key" as
        // soon as the user types a new key so only one GoButton appears per screen region.
        val canContinueWithExisting =
            onContinueWithExistingKey != null && state.maskedKey != null && state.input.isEmpty()
        if (canContinueWithExisting) {
            ApiKeyContinueButton(
                onContinueWithExistingKey = onContinueWithExistingKey,
                enabled = !state.isSaving,
            )
        } else {
            GoButton(
                text = stringResource(Res.string.key_save),
                onClick = actions.onSave,
                enabled = state.canSave,
                modifier = Modifier.fillMaxWidth().testTag(KEY_SAVE_TAG),
            )
        }
        if (onSkip != null) {
            ApiKeySkipButton(onSkip = onSkip, enabled = !state.isSaving)
        }
    }
}

@Composable
private fun ApiKeyTitleRow(onShowByok: (() -> Unit)?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(Res.string.key_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (onShowByok != null) {
            val helpDescription = stringResource(Res.string.key_byok_help)
            IconButton(onClick = onShowByok, modifier = Modifier.testTag(KEY_BYOK_HELP_TAG)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = helpDescription,
                )
            }
        }
    }
}

@Composable
private fun ApiKeyContinueButton(
    onContinueWithExistingKey: () -> Unit,
    enabled: Boolean,
) {
    GoButton(
        text = stringResource(Res.string.key_continue),
        onClick = onContinueWithExistingKey,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().testTag(KEY_CONTINUE_TAG),
    )
}

@Composable
private fun ApiKeySkipButton(
    onSkip: () -> Unit,
    enabled: Boolean,
) {
    TextButton(
        onClick = onSkip,
        enabled = enabled,
        modifier = Modifier.testTag(KEY_SKIP_TAG),
    ) {
        Text(stringResource(Res.string.key_skip))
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

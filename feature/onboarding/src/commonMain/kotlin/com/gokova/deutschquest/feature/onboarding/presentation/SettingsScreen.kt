package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.gokova.deutschquest.core.ui.component.ChoiceChip
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference
import com.gokova.deutschquest.feature.onboarding.generated.resources.Res
import com.gokova.deutschquest.feature.onboarding.generated.resources.key_byok_help
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_back
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_interface_language_label
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_key_add
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_key_label
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_key_remove
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_key_remove_cancel
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_key_remove_confirm_action
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_key_remove_confirm_body
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_key_remove_confirm_title
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_key_replace
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_theme_dark
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_theme_label
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_theme_light
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_theme_system
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_title
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_tutor_language_label
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_update_failed
import com.gokova.deutschquest.feature.onboarding.generated.resources.settings_version_label
import com.gokova.deutschquest.feature.onboarding.rememberAppLocaleOpener
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

internal const val SETTINGS_BACK_TAG = "settings_back"
internal const val SETTINGS_KEY_MASKED_TAG = "settings_key_masked"
internal const val SETTINGS_KEY_ADD_TAG = "settings_key_add"
internal const val SETTINGS_KEY_REPLACE_TAG = "settings_key_replace"
internal const val SETTINGS_KEY_REMOVE_TAG = "settings_key_remove"
internal const val SETTINGS_KEY_HELP_TAG = "settings_key_help"
internal const val SETTINGS_KEY_REMOVE_CONFIRM_TAG = "settings_key_remove_confirm"
internal const val SETTINGS_KEY_REMOVE_CANCEL_TAG = "settings_key_remove_cancel"
internal const val SETTINGS_INTERFACE_LANGUAGE_ROW_TAG = "settings_interface_language_row"
internal const val SETTINGS_VERSION_TAG = "settings_version"
internal const val SETTINGS_THEME_SYSTEM_TAG = "settings_theme_system"
internal const val SETTINGS_THEME_DARK_TAG = "settings_theme_dark"
internal const val SETTINGS_THEME_LIGHT_TAG = "settings_theme_light"
internal const val SETTINGS_TUTOR_LANGUAGE_PREFIX_TAG = "settings_tutor_language_"

/** Settings: tutor language, theme, Gemini key (masked, Replace/Remove), version, interface
 * language (hidden below Android 13). Reached from the gear icon on Practice. */
@Composable
internal fun SettingsScreen(
    onBack: () -> Unit,
    onReplaceKey: () -> Unit,
    onShowByok: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val updateFailedMessage = stringResource(Res.string.settings_update_failed)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel.events, lifecycleOwner, updateFailedMessage) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    SettingsUiEvent.UpdateFailed ->
                        snackbarHostState.showSnackbar(updateFailedMessage)
                }
            }
        }
    }

    SettingsContent(
        uiState = uiState,
        actions =
            SettingsActions(
                onBack = onBack,
                onReplaceKey = onReplaceKey,
                onThemeSelected = viewModel::onThemeSelected,
                onTutorLanguageSelected = viewModel::onTutorLanguageSelected,
                onRemoveTapped = viewModel::onRemoveTapped,
                onRemoveCancelled = viewModel::onRemoveCancelled,
                onRemoveConfirmed = viewModel::onRemoveConfirmed,
                onShowByok = onShowByok,
            ),
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

/** Bundles [SettingsContent]'s callbacks so the composable stays under the parameter-count
 * and length limits. */
data class SettingsActions(
    val onBack: () -> Unit = {},
    val onReplaceKey: () -> Unit = {},
    val onThemeSelected: (ThemePreference) -> Unit = {},
    val onTutorLanguageSelected: (AppLanguage) -> Unit = {},
    val onRemoveTapped: () -> Unit = {},
    val onRemoveCancelled: () -> Unit = {},
    val onRemoveConfirmed: () -> Unit = {},
    val onShowByok: (() -> Unit)? = null,
)

@Composable
fun SettingsContent(
    uiState: SettingsUiState,
    actions: SettingsActions,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MaterialTheme.spacing.screenHorizontal)
                    .padding(bottom = MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            SettingsTopBar(onBack = actions.onBack)
            TutorLanguageRow(
                label = stringResource(Res.string.settings_tutor_language_label),
                selected = uiState.tutorLanguage,
                onTutorLanguageSelected = actions.onTutorLanguageSelected,
                tagPrefix = SETTINGS_TUTOR_LANGUAGE_PREFIX_TAG,
            )
            HorizontalDivider()
            ThemeRow(selected = uiState.theme, onThemeSelected = actions.onThemeSelected)
            HorizontalDivider()
            KeySection(uiState, actions)
            HorizontalDivider()
            if (uiState.showsInterfaceLanguageRow) {
                InterfaceLanguageRow()
                HorizontalDivider()
            }
            Text(
                text = stringResource(Res.string.settings_version_label, uiState.versionName),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag(SETTINGS_VERSION_TAG),
            )
        }
    }
}

@Composable
private fun SettingsTopBar(onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        val backDescription = stringResource(Res.string.settings_back)
        IconButton(onClick = onBack, modifier = Modifier.testTag(SETTINGS_BACK_TAG)) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = backDescription,
            )
        }
        Text(
            text = stringResource(Res.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
        )
    }
}

@Composable
private fun InterfaceLanguageRow() {
    val openLocaleSettings = rememberAppLocaleOpener()
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = MaterialTheme.spacing.minTouchTarget)
                .clickable(role = Role.Button, onClick = openLocaleSettings)
                .testTag(SETTINGS_INTERFACE_LANGUAGE_ROW_TAG),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.settings_interface_language_label),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun ThemeRow(
    selected: ThemePreference,
    onThemeSelected: (ThemePreference) -> Unit,
) {
    Text(
        stringResource(Res.string.settings_theme_label),
        style = MaterialTheme.typography.titleMedium,
    )
    FlowRow(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        ChoiceChip(
            text = stringResource(Res.string.settings_theme_system),
            selected = selected == ThemePreference.SYSTEM,
            onClick = { onThemeSelected(ThemePreference.SYSTEM) },
            modifier = Modifier.testTag(SETTINGS_THEME_SYSTEM_TAG),
        )
        ChoiceChip(
            text = stringResource(Res.string.settings_theme_dark),
            selected = selected == ThemePreference.DARK,
            onClick = { onThemeSelected(ThemePreference.DARK) },
            modifier = Modifier.testTag(SETTINGS_THEME_DARK_TAG),
        )
        ChoiceChip(
            text = stringResource(Res.string.settings_theme_light),
            selected = selected == ThemePreference.LIGHT,
            onClick = { onThemeSelected(ThemePreference.LIGHT) },
            modifier = Modifier.testTag(SETTINGS_THEME_LIGHT_TAG),
        )
    }
}

@Composable
private fun KeySection(
    uiState: SettingsUiState,
    actions: SettingsActions,
) {
    KeySectionHeader(onShowByok = actions.onShowByok)
    if (uiState.maskedKey == null) {
        TextButton(
            onClick = actions.onReplaceKey,
            modifier = Modifier.testTag(SETTINGS_KEY_ADD_TAG),
        ) { Text(stringResource(Res.string.settings_key_add)) }
    } else {
        Text(
            text = uiState.maskedKey,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag(SETTINGS_KEY_MASKED_TAG),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            TextButton(
                onClick = actions.onReplaceKey,
                modifier = Modifier.testTag(SETTINGS_KEY_REPLACE_TAG),
            ) { Text(stringResource(Res.string.settings_key_replace)) }
            TextButton(
                onClick = actions.onRemoveTapped,
                modifier = Modifier.testTag(SETTINGS_KEY_REMOVE_TAG),
            ) { Text(stringResource(Res.string.settings_key_remove)) }
        }
    }
    if (uiState.showingRemoveConfirm) {
        RemoveKeyConfirmDialog(actions)
    }
}

@Composable
private fun KeySectionHeader(onShowByok: (() -> Unit)?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(Res.string.settings_key_label),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        if (onShowByok != null) {
            val helpDescription = stringResource(Res.string.key_byok_help)
            IconButton(
                onClick = onShowByok,
                modifier = Modifier.testTag(SETTINGS_KEY_HELP_TAG),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = helpDescription,
                )
            }
        }
    }
}

@Composable
private fun RemoveKeyConfirmDialog(actions: SettingsActions) {
    AlertDialog(
        onDismissRequest = actions.onRemoveCancelled,
        title = { Text(stringResource(Res.string.settings_key_remove_confirm_title)) },
        text = { Text(stringResource(Res.string.settings_key_remove_confirm_body)) },
        confirmButton = {
            TextButton(
                onClick = actions.onRemoveConfirmed,
                modifier = Modifier.testTag(SETTINGS_KEY_REMOVE_CONFIRM_TAG),
            ) { Text(stringResource(Res.string.settings_key_remove_confirm_action)) }
        },
        dismissButton = {
            TextButton(
                onClick = actions.onRemoveCancelled,
                modifier = Modifier.testTag(SETTINGS_KEY_REMOVE_CANCEL_TAG),
            ) { Text(stringResource(Res.string.settings_key_remove_cancel)) }
        },
    )
}

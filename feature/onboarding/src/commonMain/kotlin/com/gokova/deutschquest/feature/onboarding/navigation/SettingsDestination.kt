package com.gokova.deutschquest.feature.onboarding.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.gokova.deutschquest.feature.onboarding.presentation.SettingsScreen

/** Adds the Settings screen, reached from the gear icon on Practice. [onReplaceKey] opens the
 * key screen (shared [ApiKeyRoute]) for both Replace (a key exists) and Add key (none does),
 * and [onShowByok] opens the BYOK help dialog from the Gemini key section. */
fun NavGraphBuilder.settingsDestination(
    onBack: () -> Unit,
    onReplaceKey: () -> Unit,
    onShowByok: (() -> Unit)? = null,
) {
    composable<SettingsRoute> {
        SettingsScreen(
            onBack = onBack,
            onReplaceKey = onReplaceKey,
            onShowByok = onShowByok,
        )
    }
}

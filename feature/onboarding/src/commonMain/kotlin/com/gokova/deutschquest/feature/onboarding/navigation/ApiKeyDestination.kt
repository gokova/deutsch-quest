package com.gokova.deutschquest.feature.onboarding.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.gokova.deutschquest.feature.onboarding.presentation.ApiKeyNavActions
import com.gokova.deutschquest.feature.onboarding.presentation.ApiKeyScreen

/** Adds the key screen to a navigation graph; [onKeySaved] runs after a key is stored, and
 * [onShowByok] opens the BYOK help dialog when tapped beside the key field. */
fun NavGraphBuilder.apiKeyDestination(
    onKeySaved: () -> Unit,
    onShowByok: (() -> Unit)? = null,
) {
    composable<ApiKeyRoute> {
        ApiKeyScreen(
            onKeySaved = onKeySaved,
            navActions = ApiKeyNavActions(onShowByok = onShowByok),
        )
    }
}

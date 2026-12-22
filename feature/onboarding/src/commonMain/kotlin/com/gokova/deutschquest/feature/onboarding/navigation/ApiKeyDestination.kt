package com.gokova.deutschquest.feature.onboarding.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.gokova.deutschquest.feature.onboarding.presentation.ApiKeyScreen

/** Adds the key screen to a navigation graph; [onKeySaved] runs after a key is stored. */
fun NavGraphBuilder.apiKeyDestination(onKeySaved: () -> Unit) {
    composable<ApiKeyRoute> { ApiKeyScreen(onKeySaved = onKeySaved) }
}

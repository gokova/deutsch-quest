package com.gokova.deutschquest.feature.practice.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.gokova.deutschquest.feature.practice.presentation.SessionScreen

/** Adds the Lückentext session screen to a navigation graph. */
fun NavGraphBuilder.sessionDestination(navigation: SessionNavigation) {
    composable<SessionRoute> { entry ->
        SessionScreen(options = entry.toRoute<SessionRoute>().toOptions(), navigation = navigation)
    }
}

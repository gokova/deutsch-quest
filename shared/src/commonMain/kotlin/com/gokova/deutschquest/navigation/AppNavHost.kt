package com.gokova.deutschquest.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gokova.deutschquest.feature.template.navigation.TemplateRoute
import com.gokova.deutschquest.feature.template.presentation.TemplateCounterScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = TemplateRoute,
        modifier = modifier,
    ) {
        composable<TemplateRoute> {
            TemplateCounterScreen()
        }
    }
}

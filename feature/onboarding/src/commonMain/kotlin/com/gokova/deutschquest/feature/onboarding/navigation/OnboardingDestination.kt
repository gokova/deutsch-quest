package com.gokova.deutschquest.feature.onboarding.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.gokova.deutschquest.feature.onboarding.presentation.ApiKeyNavActions
import com.gokova.deutschquest.feature.onboarding.presentation.ApiKeyScreen
import com.gokova.deutschquest.feature.onboarding.presentation.OnboardingDoneScreen
import com.gokova.deutschquest.feature.onboarding.presentation.OnboardingLanguagesScreen

/**
 * The 3-step onboarding graph: languages, key (Skip opens the BYOK dialog via [onSkip] and
 * tapping "Not now" advances to step 3 [OnboardingDoneRoute] while outside-tap/back only closes
 * the dialog; the (?) opens the same dialog via [onShowByok] and just closes on dismiss; a key
 * already stored shows "Next" instead of forcing re-entry), done. [onFinished] runs once step 3's
 * Done is tapped.
 */
fun NavGraphBuilder.onboardingDestination(
    navController: NavHostController,
    onFinished: () -> Unit,
    onShowByok: () -> Unit,
    onSkip: () -> Unit,
) {
    navigation<OnboardingGraphRoute>(startDestination = OnboardingLanguagesRoute) {
        composable<OnboardingLanguagesRoute> {
            OnboardingLanguagesScreen(
                onNext = {
                    navController.navigate(OnboardingKeyRoute) { launchSingleTop = true }
                },
            )
        }
        composable<OnboardingKeyRoute> {
            val openDone = {
                navController.navigate(OnboardingDoneRoute) { launchSingleTop = true }
            }
            ApiKeyScreen(
                onKeySaved = openDone,
                navActions =
                    ApiKeyNavActions(
                        onSkip = onSkip,
                        onShowByok = onShowByok,
                        onContinueWithExistingKey = openDone,
                    ),
            )
        }
        composable<OnboardingDoneRoute> {
            OnboardingDoneScreen(onFinished = onFinished)
        }
    }
}

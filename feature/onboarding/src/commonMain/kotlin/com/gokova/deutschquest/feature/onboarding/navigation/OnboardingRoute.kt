package com.gokova.deutschquest.feature.onboarding.navigation

import kotlinx.serialization.Serializable

/** The onboarding nav graph (EXPERIENCE.md: "Onboarding is its own graph"). */
@Serializable
data object OnboardingGraphRoute

@Serializable
data object OnboardingLanguagesRoute

@Serializable
data object OnboardingKeyRoute

@Serializable
data object OnboardingDoneRoute

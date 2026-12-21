package com.gokova.deutschquest.feature.onboarding.presentation

data class ApiKeyActions(
    val onInputChange: (String) -> Unit = {},
    val onSave: () -> Unit = {},
)

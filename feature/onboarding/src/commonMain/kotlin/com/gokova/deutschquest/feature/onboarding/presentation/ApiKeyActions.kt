package com.gokova.deutschquest.feature.onboarding.presentation

data class ApiKeyActions(
    val onInputChange: (String) -> Unit = {},
    val onSave: () -> Unit = {},
)

/**
 * Optional navigation hooks for [ApiKeyContent]/[ApiKeyScreen] (Skip, the (?) help, and
 * continuing past an already-stored key); Settings' Replace/Add-key screen wires [onShowByok]
 * and leaves [onSkip] and [onContinueWithExistingKey] null. Bundled so the composables stay
 * under the parameter-count limit.
 */
data class ApiKeyNavActions(
    val onSkip: (() -> Unit)? = null,
    val onShowByok: (() -> Unit)? = null,
    val onContinueWithExistingKey: (() -> Unit)? = null,
)

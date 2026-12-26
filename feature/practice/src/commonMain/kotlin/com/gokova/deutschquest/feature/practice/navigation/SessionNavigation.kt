package com.gokova.deutschquest.feature.practice.navigation

/** Where a session screen can lead. */
data class SessionNavigation(
    val onBack: () -> Unit,
    /** Repeat and Harder: replace this session with a new one. */
    val onRestart: (SessionRoute) -> Unit,
    val onNewTopic: () -> Unit,
    val onOtherExercise: () -> Unit,
)

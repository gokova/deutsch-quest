package com.gokova.deutschquest.feature.practice.navigation

import androidx.compose.runtime.Composable
import com.gokova.deutschquest.feature.practice.presentation.SetupSheet

/** The Lückentext setup sheet over Practice; [onStart] gets the route to open. */
@Composable
fun LueckentextSetupSheet(
    showTopicRow: Boolean,
    onStart: (SessionRoute) -> Unit,
    onDismiss: () -> Unit,
) = SetupSheet(showTopicRow = showTopicRow, onStart = onStart, onDismiss = onDismiss)

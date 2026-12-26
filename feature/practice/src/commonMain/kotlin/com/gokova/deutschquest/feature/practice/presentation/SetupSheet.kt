package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gokova.deutschquest.core.ui.theme.extendedColors
import com.gokova.deutschquest.feature.practice.navigation.SessionRoute
import com.gokova.deutschquest.feature.practice.navigation.toRoute
import org.koin.compose.viewmodel.koinViewModel

/**
 * The Lückentext setup sheet. With [showTopicRow] it opens scrolled to the Topic row
 * (New topic, E01-REQ-41).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SetupSheet(
    showTopicRow: Boolean,
    onStart: (SessionRoute) -> Unit,
    onDismiss: () -> Unit,
) {
    val viewModel: SetupViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.load() }

    val actions =
        remember(viewModel, onStart) {
            SetupActions(
                onLevel = { viewModel.onEdit { withLevel(it) } },
                onCount = { viewModel.onEdit { withCount(it) } },
                onMode = { viewModel.onEdit { withMode(it) } },
                focus =
                    SetupRowActions(
                        onPick = { viewModel.onEdit { withFocus(it) } },
                        onCustomText = { viewModel.onEdit { withCustomFocus(it) } },
                    ),
                topic =
                    SetupRowActions(
                        onPick = { viewModel.onEdit { withTopic(it) } },
                        onCustomText = { viewModel.onEdit { withCustomTopic(it) } },
                    ),
                onStart = {
                    (viewModel.uiState.value as? SetupUiState.Content)?.let { content ->
                        val route = content.chosenOptions().toRoute()
                        viewModel.reset()
                        onStart(route)
                    }
                },
            )
        }

    ModalBottomSheet(
        onDismissRequest = {
            viewModel.reset()
            onDismiss()
        },
        // Never half open: it goes from hidden to fully expanded and back.
        sheetState =
            rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
            ),
        containerColor = MaterialTheme.extendedColors.surfaceRaised,
        // The sheet stops below the status bar. Reaching it, the top inset changes the sheet's
        // height while it is dragged, and a nearly full-screen sheet shakes.
        modifier = Modifier.statusBarsPadding(),
        contentWindowInsets = { WindowInsets.navigationBars },
    ) {
        (uiState as? SetupUiState.Content)?.let { content ->
            SetupSheetContent(state = content, actions = actions, showTopicRow = showTopicRow)
        }
    }
}

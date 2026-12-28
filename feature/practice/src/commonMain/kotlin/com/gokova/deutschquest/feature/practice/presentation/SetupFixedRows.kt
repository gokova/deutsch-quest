package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.ui.component.ChoiceChip
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.setup_count
import com.gokova.deutschquest.feature.practice.generated.resources.setup_level
import com.gokova.deutschquest.feature.practice.generated.resources.setup_mode
import org.jetbrains.compose.resources.stringResource

private val ITEM_COUNTS = listOf(6, 8, 10)

/** Level, Count and Mode: the rows with a fixed set of chips. */
@Composable
internal fun SetupFixedRows(
    state: SetupUiState.Content,
    actions: SetupActions,
) {
    SetupRow(stringResource(Res.string.setup_level)) {
        Level.entries.forEach { level ->
            ChoiceChip(
                text = level.code,
                selected = level in state.options.levels,
                onClick = { actions.onLevel(level) },
            )
        }
    }
    SetupRow(stringResource(Res.string.setup_count)) {
        ITEM_COUNTS.forEach { count ->
            ChoiceChip(
                text = count.toString(),
                selected = count == state.options.itemCount,
                onClick = { actions.onCount(count) },
            )
        }
    }
    SetupRow(stringResource(Res.string.setup_mode)) {
        PracticeMode.entries.forEach { mode ->
            ChoiceChip(
                text = stringResource(mode.label()),
                selected = mode == state.options.mode,
                onClick = { actions.onMode(mode) },
            )
        }
    }
}

/** A titled, wrapping row of chips. */
@Composable
internal fun SetupRow(
    title: String,
    modifier: Modifier = Modifier,
    chips: @Composable () -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        ) {
            chips()
        }
    }
}

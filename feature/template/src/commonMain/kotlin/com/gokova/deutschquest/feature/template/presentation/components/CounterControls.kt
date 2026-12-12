package com.gokova.deutschquest.feature.template.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.template.generated.resources.Res
import com.gokova.deutschquest.feature.template.generated.resources.counter_reset
import com.gokova.deutschquest.feature.template.presentation.TemplateCounterActions
import org.jetbrains.compose.resources.stringResource

@Composable
fun CounterControls(
    actions: TemplateCounterActions,
    isResetEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        FilledTonalButton(
            onClick = actions.onDecrement,
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = "-",
                style = MaterialTheme.typography.titleLarge,
            )
        }

        FilledTonalButton(
            onClick = actions.onIncrement,
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = "+",
                style = MaterialTheme.typography.titleLarge,
            )
        }

        OutlinedButton(
            onClick = actions.onReset,
            enabled = isResetEnabled,
            modifier = Modifier.weight(1f),
        ) {
            Text(text = stringResource(Res.string.counter_reset))
        }
    }
}

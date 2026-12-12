package com.gokova.deutschquest.feature.template.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.template.generated.resources.Res
import com.gokova.deutschquest.feature.template.generated.resources.counter_value_label
import org.jetbrains.compose.resources.stringResource

@Composable
fun CounterDisplayCard(
    count: Int,
    modifier: Modifier = Modifier,
) {
    val countDescription = "${stringResource(Res.string.counter_value_label)}: $count"

    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .semantics { contentDescription = countDescription },
        shape = MaterialTheme.shapes.medium,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.large),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        ) {
            Text(
                text = stringResource(Res.string.counter_value_label),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.displayLarge,
            )
        }
    }
}

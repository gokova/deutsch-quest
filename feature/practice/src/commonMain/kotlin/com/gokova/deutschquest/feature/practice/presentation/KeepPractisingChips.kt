package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.gokova.deutschquest.core.ui.component.ChoiceChip
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.summary_harder
import com.gokova.deutschquest.feature.practice.generated.resources.summary_new_topic
import com.gokova.deutschquest.feature.practice.generated.resources.summary_other_exercise
import com.gokova.deutschquest.feature.practice.generated.resources.summary_repeat
import org.jetbrains.compose.resources.stringResource

/** Repeat, Harder, New topic and Other exercise. */
@Composable
internal fun KeepPractisingChips(
    actions: KeepPractisingActions,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth().padding(top = MaterialTheme.spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        listOf(
            Res.string.summary_repeat to actions.onRepeat,
            Res.string.summary_harder to actions.onHarder,
            Res.string.summary_new_topic to actions.onNewTopic,
            Res.string.summary_other_exercise to actions.onOtherExercise,
        ).forEach { (label, onClick) ->
            ChoiceChip(text = stringResource(label), selected = false, onClick = onClick)
        }
    }
}

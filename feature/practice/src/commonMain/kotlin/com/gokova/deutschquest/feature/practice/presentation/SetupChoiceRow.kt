package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.core.ui.component.ChoiceChip
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.setup_custom
import com.gokova.deutschquest.feature.practice.generated.resources.setup_custom_placeholder
import com.gokova.deutschquest.feature.practice.generated.resources.setup_tutor_picks
import org.jetbrains.compose.resources.stringResource

/** A Focus or Topic row: the chips, then Tutor picks, then Custom with its inline field. */
@Composable
internal fun SetupChoiceRow(
    title: String,
    row: SetupRowState,
    actions: SetupRowActions,
    tag: String,
    modifier: Modifier = Modifier,
) {
    val (chips, selected, customText) = row
    Column(
        modifier = modifier.testTag(tag),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        SetupRow(title) {
            uniqueChips(chips, selected).forEach { (value, label) ->
                ChoiceChip(
                    text = label,
                    selected = customText == null && value == selected,
                    onClick = { actions.onPick(value) },
                )
            }
            ChoiceChip(
                text = stringResource(Res.string.setup_tutor_picks),
                selected = customText == null && selected == null,
                onClick = { actions.onPick(null) },
            )
            ChoiceChip(
                text = stringResource(Res.string.setup_custom),
                selected = customText != null,
                onClick = { actions.onCustomText(customText.orEmpty()) },
            )
        }
        if (customText != null) {
            OutlinedTextField(
                value = customText,
                onValueChange = actions.onCustomText,
                modifier = Modifier.fillMaxWidth().testTag(tag + "_custom"),
                placeholder = { Text(stringResource(Res.string.setup_custom_placeholder)) },
                singleLine = true,
            )
        }
    }
}

/** A preset focus is stored as a mistake-category code and shown in the interface language. */
@Composable
private fun chipLabel(value: String): String =
    MistakeCategory.fromCode(value)?.let { stringResource(it.label()) } ?: value

/** Drops label collisions between cached AI text and a remembered preset code, keeping selected. */
@Composable
private fun uniqueChips(
    chips: List<String>,
    selected: String?,
): List<Pair<String, String>> =
    chips
        .map { it to chipLabel(it) }
        .groupBy { (_, label) -> label.lowercase() }
        .values
        .map { group -> group.firstOrNull { (value, _) -> value == selected } ?: group.first() }

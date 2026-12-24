package com.gokova.deutschquest.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription as semanticsContentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected as semanticsSelected
import androidx.compose.ui.tooling.preview.Preview
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.core.ui.theme.extendedColors
import com.gokova.deutschquest.core.ui.theme.full
import com.gokova.deutschquest.core.ui.theme.spacing

/**
 * One option in a row of mutually-exclusive choices (DESIGN.md's "Choice chip"): `go`/`on-go`
 * when [selected], `surface-high`/`ink-primary` otherwise, so the active pick reads clearly
 * next to the others instead of only a font-weight difference. Also exposes [selected] as
 * semantics (`SemanticsProperties.Selected`, via `assertIsSelected`/`assertIsNotSelected` in
 * tests), so it's both accessible and testable without inspecting rendered colors.
 */
@Composable
fun ChoiceChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val colors = MaterialTheme.extendedColors
    Button(
        onClick = onClick,
        modifier =
            modifier
                .heightIn(min = MaterialTheme.spacing.minTouchTarget)
                .semantics {
                    semanticsSelected = selected
                    if (contentDescription != null) {
                        semanticsContentDescription = contentDescription
                    }
                },
        shape = MaterialTheme.shapes.full,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = if (selected) colors.go else colors.surfaceHigh,
                contentColor = if (selected) colors.onGo else colors.inkPrimary,
            ),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun ChoiceChipPreview(darkTheme: Boolean) {
    DeutschQuestTheme(darkTheme = darkTheme) {
        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            ChoiceChip(text = "EN", selected = true, onClick = {})
            ChoiceChip(text = "DE", selected = false, onClick = {})
        }
    }
}

@Preview
@Composable
private fun ChoiceChipDarkPreview() = ChoiceChipPreview(darkTheme = true)

@Preview
@Composable
private fun ChoiceChipLightPreview() = ChoiceChipPreview(darkTheme = false)

package com.gokova.deutschquest.core.ui.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.gokova.deutschquest.core.ui.theme.DeutschQuestTheme
import com.gokova.deutschquest.core.ui.theme.extendedColors
import com.gokova.deutschquest.core.ui.theme.full
import com.gokova.deutschquest.core.ui.theme.spacing
import androidx.compose.ui.tooling.preview.Preview

/** The round, icon-only form of the "go" button. [contentDescription] is what is read aloud. */
@Composable
fun GoIconButton(
    glyph: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.extendedColors
    FilledIconButton(
        onClick = onClick,
        modifier =
            modifier
                .size(MaterialTheme.spacing.minTouchTarget)
                .semantics { this.contentDescription = contentDescription },
        enabled = enabled,
        shape = MaterialTheme.shapes.full,
        colors =
            IconButtonDefaults.filledIconButtonColors(
                containerColor = colors.go,
                contentColor = colors.onGo,
                disabledContainerColor = colors.surfaceHigh,
                disabledContentColor = colors.inkSecondary,
            ),
    ) {
        Text(
            text = glyph,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

@Preview
@Composable
private fun GoIconButtonPreview() {
    // contentDescription is accessibility-only, never rendered: real callers supply a
    // localized string (see core:ui's Strict Localization rule), so the preview needs none.
    DeutschQuestTheme {
        GoIconButton(glyph = "↑", contentDescription = "", onClick = {})
    }
}

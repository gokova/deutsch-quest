package com.gokova.deutschquest.core.ui.component

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.gokova.deutschquest.core.ui.theme.extendedColors
import com.gokova.deutschquest.core.ui.theme.full
import com.gokova.deutschquest.core.ui.theme.spacing

/** The lime "go" pill: the one primary action of a screen region. */
@Composable
fun GoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.extendedColors
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = MaterialTheme.spacing.minTouchTarget),
        enabled = enabled,
        shape = MaterialTheme.shapes.full,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = colors.go,
                contentColor = colors.onGo,
                disabledContainerColor = colors.surfaceHigh,
                disabledContentColor = colors.inkSecondary,
            ),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

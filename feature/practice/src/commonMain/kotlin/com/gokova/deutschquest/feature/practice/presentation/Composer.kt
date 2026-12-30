package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.gokova.deutschquest.core.ui.component.GoIconButton
import com.gokova.deutschquest.core.ui.theme.extendedColors
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.session_answer_placeholder
import com.gokova.deutschquest.feature.practice.generated.resources.session_send
import com.gokova.deutschquest.feature.practice.generated.resources.session_send_glyph
import org.jetbrains.compose.resources.stringResource

internal const val SESSION_ANSWER_FIELD_TAG = "session_answer_field"
internal const val SESSION_SEND_TAG = "session_send"
private const val MAX_COMPOSER_LINES = 6

/** Enter adds a line; only the Send button sends (E01-REQ-07). */
@Composable
internal fun Composer(
    canSend: Boolean,
    unsentAnswer: String?,
    onSend: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.extendedColors
    var text by rememberSaveable { mutableStateOf(unsentAnswer.orEmpty()) }
    // Saved, so a rotation does not put the same answer over the learner's edits.
    var restored by rememberSaveable { mutableStateOf(unsentAnswer) }
    // A second identical failure can leave [unsentAnswer] unchanged, so a send restarts this too.
    var sends by rememberSaveable { mutableStateOf(0) }
    LaunchedEffect(unsentAnswer, sends) {
        if (unsentAnswer != restored) {
            restored = unsentAnswer
            if (unsentAnswer != null) text = unsentAnswer
        }
    }
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = MaterialTheme.spacing.small),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text(stringResource(Res.string.session_answer_placeholder)) },
            maxLines = MAX_COMPOSER_LINES,
            shape = MaterialTheme.shapes.large,
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceRaised,
                    unfocusedContainerColor = colors.surfaceRaised,
                    focusedBorderColor = colors.outline,
                    unfocusedBorderColor = colors.border,
                ),
            modifier = Modifier.weight(1f).testTag(SESSION_ANSWER_FIELD_TAG),
        )
        GoIconButton(
            glyph = stringResource(Res.string.session_send_glyph),
            contentDescription = stringResource(Res.string.session_send),
            onClick = {
                if (canSend && text.isNotBlank()) {
                    onSend(text)
                    text = ""
                    restored = null
                    sends++
                }
            },
            enabled = canSend && text.isNotBlank(),
            modifier = Modifier.testTag(SESSION_SEND_TAG),
        )
    }
}

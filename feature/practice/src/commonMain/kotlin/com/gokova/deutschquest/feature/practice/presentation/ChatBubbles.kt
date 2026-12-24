package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.gokova.deutschquest.core.ui.theme.extendedColors
import com.gokova.deutschquest.core.ui.theme.spacing

private const val TYPING_DOTS = "• • •"

@Composable
internal fun MessageBubble(
    message: ChatMessageUi,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.extendedColors
    val alignment = if (message.fromUser) Arrangement.End else Arrangement.Start
    val bubbleColor = if (message.fromUser) colors.surfaceHighest else colors.surfaceHigh
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = alignment) {
        Card(
            colors = CardDefaults.cardColors(containerColor = bubbleColor),
            shape = bubbleShape(fromUser = message.fromUser),
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkPrimary,
                modifier = Modifier.padding(MaterialTheme.spacing.cardPadding),
            )
        }
    }
}

/** A tutor bubble shown while a reply is pending; [description] is what a screen reader says. */
@Composable
internal fun TypingBubble(
    description: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.extendedColors
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Card(
            modifier = Modifier.clearAndSetSemantics { contentDescription = description },
            colors = CardDefaults.cardColors(containerColor = colors.surfaceHigh),
            shape = bubbleShape(fromUser = false),
        ) {
            Text(
                text = TYPING_DOTS,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary,
                modifier = Modifier.padding(MaterialTheme.spacing.cardPadding),
            )
        }
    }
}

@Composable
private fun bubbleShape(fromUser: Boolean): Shape {
    val base = MaterialTheme.shapes.large
    val tail = MaterialTheme.shapes.extraSmall
    return if (fromUser) {
        base.copy(bottomEnd = tail.bottomEnd)
    } else {
        base.copy(bottomStart = tail.bottomStart)
    }
}

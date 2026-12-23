package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.gokova.deutschquest.core.ui.theme.extendedColors
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.session_full_text_collapse
import com.gokova.deutschquest.feature.practice.generated.resources.session_full_text_expand
import org.jetbrains.compose.resources.stringResource

internal const val SESSION_PINNED_TEXT_TAG = "session_pinned_text"
internal const val SESSION_PINNED_TOGGLE_TAG = "session_pinned_toggle"
private const val COLLAPSED_PINNED_TEXT_LINES = 3
private val GAP_NUMBER = Regex("""\(\d+\)""")
private const val WORD_BANK_MARKER = "word bank"

@Composable
internal fun PinnedTextCard(
    text: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.extendedColors
    val gapStyle = SpanStyle(color = colors.inkPrimary, fontWeight = FontWeight.Bold)
    var hasOverflow by remember(text) { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth().testTag(SESSION_PINNED_TEXT_TAG),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceRaised),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(MaterialTheme.spacing.cardPadding)) {
            val textModifier =
                if (expanded) {
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                } else {
                    Modifier.weight(1f, fill = false)
                }
            Text(
                text = text.withBoldGapNumbers(gapStyle),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkBody,
                maxLines = if (expanded) Int.MAX_VALUE else COLLAPSED_PINNED_TEXT_LINES,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { layout -> if (!expanded) hasOverflow = layout.hasVisualOverflow },
                modifier = textModifier,
            )
            if (expanded || hasOverflow) {
                val label =
                    if (expanded) {
                        Res.string.session_full_text_collapse
                    } else {
                        Res.string.session_full_text_expand
                    }
                TextButton(
                    onClick = onToggle,
                    modifier = Modifier.testTag(SESSION_PINNED_TOGGLE_TAG),
                ) {
                    Text(text = stringResource(label))
                }
            }
        }
    }
}

/**
 * DESIGN.md: the gap numbers, such as "(3)", stand out from the text around them. Only the
 * cloze paragraph can hold gap numbers; the word bank below it is a plain word list and may
 * itself contain a parenthesized number (a count, a year, a distractor), so bolding stops at
 * the word bank's own label.
 */
private fun String.withBoldGapNumbers(gapStyle: SpanStyle): AnnotatedString =
    buildAnnotatedString {
        append(this@withBoldGapNumbers)
        val boldableEnd = this@withBoldGapNumbers.indexOf(WORD_BANK_MARKER, ignoreCase = true)
            .let { if (it >= 0) it else this@withBoldGapNumbers.length }
        GAP_NUMBER.findAll(this@withBoldGapNumbers, 0).forEach { gap ->
            if (gap.range.last < boldableEnd) {
                addStyle(gapStyle, gap.range.first, gap.range.last + 1)
            }
        }
    }

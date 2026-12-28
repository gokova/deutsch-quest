package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import com.gokova.deutschquest.core.ui.theme.full
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.session_check_key
import com.gokova.deutschquest.feature.practice.generated.resources.session_failed_blocked
import com.gokova.deutschquest.feature.practice.generated.resources.session_failed_blocked_opening
import com.gokova.deutschquest.feature.practice.generated.resources.session_failed_busy
import com.gokova.deutschquest.feature.practice.generated.resources.session_failed_busy_opening
import com.gokova.deutschquest.feature.practice.generated.resources.session_failed_key
import com.gokova.deutschquest.feature.practice.generated.resources.session_failed_no_reply
import com.gokova.deutschquest.feature.practice.generated.resources.session_failed_no_reply_opening
import com.gokova.deutschquest.feature.practice.generated.resources.session_failed_rate_limit
import com.gokova.deutschquest.feature.practice.generated.resources.session_failed_rejected
import com.gokova.deutschquest.feature.practice.generated.resources.session_failed_rejected_opening
import com.gokova.deutschquest.feature.practice.generated.resources.session_failed_retired
import com.gokova.deutschquest.feature.practice.generated.resources.session_failed_unreachable
import com.gokova.deutschquest.feature.practice.generated.resources.session_failed_unreachable_opening
import com.gokova.deutschquest.feature.practice.generated.resources.session_open_failed
import com.gokova.deutschquest.feature.practice.generated.resources.session_retry
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal const val SESSION_FAILURE_TAG = "session_failure"
internal const val SESSION_RETRY_TAG = "session_retry"
internal const val SESSION_CHECK_KEY_TAG = "session_check_key"

/**
 * The failure message with its next steps. [opening] is true when the failure is all the screen
 * shows; a null [failure] there is a local problem, not a tutor one.
 */
@Composable
internal fun FailureNotice(
    failure: SessionFailure?,
    opening: Boolean,
    actions: SessionActions,
    modifier: Modifier = Modifier,
) {
    val text = failureText(failure, opening)
    if (opening) {
        ScreenFailure(text, failure, actions, modifier.testTag(SESSION_FAILURE_TAG))
    } else {
        ChatFailure(text, failure, actions, modifier.testTag(SESSION_FAILURE_TAG))
    }
}

/** The whole-screen error: the message with the buttons on their own line below it. */
@Composable
private fun ScreenFailure(
    text: String,
    failure: SessionFailure?,
    actions: SessionActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        FailureButtons(failure, actions, Alignment.CenterHorizontally)
    }
}

/**
 * The notice under the learner's bubble: one row when text and buttons fit, with the buttons
 * below the text when they do not.
 */
@Composable
private fun ChatFailure(
    text: String,
    failure: SessionFailure?,
    actions: SessionActions,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small, Alignment.End),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        FailureMessage(text)
        FailureButtons(failure, actions, Alignment.End)
    }
}

@Composable
private fun FailureMessage(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(MaterialTheme.spacing.medium),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun FailureButtons(
    failure: SessionFailure?,
    actions: SessionActions,
    side: Alignment.Horizontal,
) {
    // Retrying cannot help a retired model.
    if (failure == SessionFailure.MODEL_RETIRED) return
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small, side),
    ) {
        if (failure == SessionFailure.KEY_REJECTED) {
            NoticeButton(
                text = stringResource(Res.string.session_check_key),
                onClick = actions.onCheckKey,
                modifier = Modifier.testTag(SESSION_CHECK_KEY_TAG),
            )
        }
        NoticeButton(
            text = stringResource(Res.string.session_retry),
            onClick = actions.onRetry,
            modifier = Modifier.testTag(SESSION_RETRY_TAG),
        )
    }
}

@Composable
private fun NoticeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.full,
        colors =
            ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        border =
            ButtonDefaults
                .outlinedButtonBorder()
                .copy(brush = SolidColor(MaterialTheme.colorScheme.outline)),
        contentPadding = PaddingValues(horizontal = MaterialTheme.spacing.medium),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun failureText(
    failure: SessionFailure?,
    opening: Boolean,
): String {
    val (underAnswer, onOpening) = failureStrings(failure)
    return stringResource(if (opening) onOpening else underAnswer)
}

/** The text under an answer, and the one for the opening screen, where nothing is saved yet. */
private fun failureStrings(failure: SessionFailure?): Pair<StringResource, StringResource> =
    when (failure) {
        null -> same(Res.string.session_open_failed)
        SessionFailure.UNREACHABLE ->
            Res.string.session_failed_unreachable to Res.string.session_failed_unreachable_opening
        SessionFailure.BUSY ->
            Res.string.session_failed_busy to Res.string.session_failed_busy_opening
        SessionFailure.REJECTED ->
            Res.string.session_failed_rejected to Res.string.session_failed_rejected_opening
        SessionFailure.BLOCKED ->
            Res.string.session_failed_blocked to Res.string.session_failed_blocked_opening
        SessionFailure.RATE_LIMITED -> same(Res.string.session_failed_rate_limit)
        SessionFailure.KEY_REJECTED -> same(Res.string.session_failed_key)
        SessionFailure.MODEL_RETIRED -> same(Res.string.session_failed_retired)
        SessionFailure.NO_REPLY ->
            Res.string.session_failed_no_reply to Res.string.session_failed_no_reply_opening
    }

private fun same(text: StringResource) = text to text

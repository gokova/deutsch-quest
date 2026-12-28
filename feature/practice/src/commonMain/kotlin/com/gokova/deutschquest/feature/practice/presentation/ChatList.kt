package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.session_typing
import org.jetbrains.compose.resources.stringResource

internal const val SESSION_MESSAGE_LIST_TAG = "session_message_list"
internal const val SESSION_TYPING_TAG = "session_typing"

/** Messages, grading cards, the typing indicator and the summary, scrolled to the newest. */
@Composable
internal fun ChatList(
    state: SessionUiState.Content,
    actions: SessionActions,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val totalItems =
        state.messages.sumOf { if (it.grades.isEmpty()) 1 else 2 } +
            (if (state.isSending) 1 else 0) +
            (if (state.failure != null) 1 else 0) +
            (if (state.summary != null) 1 else 0)
    // The count alone stays the same when the typing bubble turns into a reply or a notice.
    LaunchedEffect(totalItems, state.messages.size, state.isSending, state.failure) {
        if (totalItems > 0) listState.animateScrollToItem(totalItems - 1)
    }
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth().testTag(SESSION_MESSAGE_LIST_TAG),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        state.messages.forEachIndexed { index, message ->
            item(key = "msg-$index") { MessageBubble(message) }
            if (message.grades.isNotEmpty()) {
                item(key = "grades-$index") { GradingCard(message.grades) }
            }
        }
        if (state.isSending) {
            item(key = "typing") {
                TypingBubble(
                    description = stringResource(Res.string.session_typing),
                    modifier = Modifier.testTag(SESSION_TYPING_TAG),
                )
            }
        }
        state.failure?.let { failure ->
            item(key = "failure") {
                FailureNotice(failure, opening = false, actions, Modifier.fillMaxWidth())
            }
        }
        state.summary?.let { summary ->
            item(key = "summary") { SessionSummaryCard(summary, actions.keepPractising) }
        }
    }
}

package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.gokova.deutschquest.core.ui.theme.spacing

/** AwaitingAnswer/AwaitingReply/Finished: pinned text, chat, composer. */
@Composable
internal fun SessionBody(
    state: SessionUiState.Content,
    actions: SessionActions,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = MaterialTheme.spacing.screenHorizontal)
                .padding(top = MaterialTheme.spacing.extraSmall),
    ) {
        // Expanded, the text takes at most half of the screen and scrolls inside it. A cap, not a
        // weight: a weight would reserve that half even while the card is collapsed.
        val pinnedMaxHeight = maxHeight / 2
        Column(modifier = Modifier.fillMaxSize()) {
            if (state.pinnedText.isNotEmpty()) {
                PinnedTextCard(
                    text = state.pinnedText,
                    expanded = expanded,
                    onToggle = { expanded = !expanded },
                    modifier =
                        Modifier
                            .heightIn(max = pinnedMaxHeight)
                            .padding(bottom = MaterialTheme.spacing.small),
                )
            }
            ChatList(
                state = state,
                actions = actions,
                modifier = Modifier.weight(1f),
            )
            if (!state.isFinished) {
                Composer(
                    canSend = !state.isSending && state.failure?.blocksSend != true,
                    unsentAnswer = state.unsentAnswer,
                    onSend = actions.onSend,
                )
            }
        }
    }
}

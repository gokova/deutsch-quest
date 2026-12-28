package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.testTag
import com.gokova.deutschquest.core.ui.component.GoButton
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.practice_luckentext_tile
import com.gokova.deutschquest.feature.practice.generated.resources.setup_focus
import com.gokova.deutschquest.feature.practice.generated.resources.setup_start
import com.gokova.deutschquest.feature.practice.generated.resources.setup_topic
import org.jetbrains.compose.resources.stringResource

internal const val SETUP_START_TAG = "setup_start"
internal const val SETUP_FOCUS_TAG = "setup_focus"
internal const val SETUP_TOPIC_TAG = "setup_topic"

/** The sheet's rows and its Start button; previews and tests render this. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SetupSheetContent(
    state: SetupUiState.Content,
    actions: SetupActions,
    modifier: Modifier = Modifier,
    showTopicRow: Boolean = false,
) {
    val topicRequester = remember { BringIntoViewRequester() }
    // bringIntoView does nothing before the first layout, and on iOS effects can run before it.
    var topicPlaced by remember { mutableStateOf(false) }
    LaunchedEffect(showTopicRow, topicPlaced) {
        if (showTopicRow && topicPlaced) topicRequester.bringIntoView()
    }
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MaterialTheme.spacing.sheetHorizontal)
                .padding(bottom = MaterialTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        Text(
            text = stringResource(Res.string.practice_luckentext_tile),
            style = MaterialTheme.typography.headlineSmall,
        )
        SetupFixedRows(state = state, actions = actions)
        SetupChoiceRow(
            title = stringResource(Res.string.setup_focus),
            row = SetupRowState(state.focusChips, state.options.focus, state.customFocus),
            actions = actions.focus,
            tag = SETUP_FOCUS_TAG,
        )
        SetupChoiceRow(
            title = stringResource(Res.string.setup_topic),
            row = SetupRowState(state.topicChips, state.options.topic, state.customTopic),
            actions = actions.topic,
            tag = SETUP_TOPIC_TAG,
            modifier =
                Modifier
                    .bringIntoViewRequester(topicRequester)
                    .onPlaced { topicPlaced = true },
        )
        GoButton(
            text = stringResource(Res.string.setup_start),
            onClick = actions.onStart,
            modifier = Modifier.fillMaxWidth().testTag(SETUP_START_TAG),
        )
    }
}

package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ui.theme.extendedColors
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.practice_luckentext_tile
import com.gokova.deutschquest.feature.practice.generated.resources.session_back
import com.gokova.deutschquest.feature.practice.generated.resources.session_setup_summary
import org.jetbrains.compose.resources.stringResource

internal const val SESSION_BACK_TAG = "session_back"

/** Back arrow, exercise name and the setup summary; shown from the first moment. */
@Composable
internal fun SessionHeader(
    options: SessionOptions,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(end = MaterialTheme.spacing.screenHorizontal),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag(SESSION_BACK_TAG)) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(Res.string.session_back),
            )
        }
        Column {
            Text(
                text = stringResource(Res.string.practice_luckentext_tile),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.extendedColors.inkPrimary,
            )
            Text(
                text =
                    stringResource(
                        Res.string.session_setup_summary,
                        options.levels.joinToString("+") { it.code },
                        options.itemCount,
                        stringResource(options.mode.label()),
                    ),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.extendedColors.inkSecondary,
            )
        }
    }
}

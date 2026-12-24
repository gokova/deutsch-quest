package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.gokova.deutschquest.core.ui.theme.extendedColors
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.practice_key_action
import com.gokova.deutschquest.feature.practice.generated.resources.practice_luckentext_tile
import com.gokova.deutschquest.feature.practice.generated.resources.practice_luckentext_tile_description
import com.gokova.deutschquest.feature.practice.generated.resources.practice_title
import org.jetbrains.compose.resources.stringResource

internal const val PRACTICE_KEY_ACTION_TAG = "practice_key_action"
internal const val PRACTICE_LUECKENTEXT_TILE_TAG = "practice_luckentext_tile"

/** The Practice start screen: the Lückentext tile (E01) plus the way back to the key screen. */
@Composable
fun PracticeScreen(
    onOpenKey: () -> Unit,
    onStartLueckentext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = MaterialTheme.spacing.screenHorizontal)
                    .padding(top = MaterialTheme.spacing.extraLarge),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            Text(
                text = stringResource(Res.string.practice_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            LueckentextTile(onClick = onStartLueckentext)
            TextButton(
                onClick = onOpenKey,
                modifier =
                    Modifier
                        .heightIn(min = MaterialTheme.spacing.minTouchTarget)
                        .testTag(PRACTICE_KEY_ACTION_TAG),
            ) {
                Text(
                    text = stringResource(Res.string.practice_key_action),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

/** DESIGN.md's Exercise tile: `surface-raised`, `md` corners, no icon or badge. */
@Composable
private fun LueckentextTile(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = MaterialTheme.spacing.minTouchTarget)
                .testTag(PRACTICE_LUECKENTEXT_TILE_TAG),
        shape = MaterialTheme.shapes.medium,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.extendedColors.surfaceRaised,
            ),
    ) {
        Column(modifier = Modifier.padding(MaterialTheme.spacing.cardPadding)) {
            Text(
                text = stringResource(Res.string.practice_luckentext_tile),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.extendedColors.inkPrimary,
            )
            Text(
                text = stringResource(Res.string.practice_luckentext_tile_description),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.extendedColors.inkSecondary,
            )
        }
    }
}

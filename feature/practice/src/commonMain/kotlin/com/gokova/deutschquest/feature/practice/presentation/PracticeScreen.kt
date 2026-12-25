package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.gokova.deutschquest.core.ui.theme.extendedColors
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.practice_luckentext_tile
import com.gokova.deutschquest.feature.practice.generated.resources.practice_luckentext_tile_description
import com.gokova.deutschquest.feature.practice.generated.resources.practice_settings_action
import com.gokova.deutschquest.feature.practice.generated.resources.practice_title
import org.jetbrains.compose.resources.stringResource

internal const val PRACTICE_SETTINGS_ACTION_TAG = "practice_settings_action"
internal const val PRACTICE_LUECKENTEXT_TILE_TAG = "practice_luckentext_tile"

/**
 * The Practice start screen: a gear icon to Settings, plus the Lückentext tile (E01). With no
 * AI key stored, tapping the tile opens the BYOK dialog instead of starting a session.
 */
@Composable
fun PracticeScreen(
    hasKey: Boolean,
    onOpenSettings: () -> Unit,
    onStartLueckentext: () -> Unit,
    onNoKeyTileTap: () -> Unit,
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MaterialTheme.spacing.screenHorizontal)
                    .padding(
                        top = MaterialTheme.spacing.extraLarge,
                        bottom = MaterialTheme.spacing.large,
                    ),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            ) {
                Text(
                    text = stringResource(Res.string.practice_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                val settingsDescription = stringResource(Res.string.practice_settings_action)
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag(PRACTICE_SETTINGS_ACTION_TAG),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = settingsDescription,
                    )
                }
            }
            LueckentextTile(onClick = if (hasKey) onStartLueckentext else onNoKeyTileTap)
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

package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.gokova.deutschquest.core.ui.theme.extendedColors
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.session_summary_level
import com.gokova.deutschquest.feature.practice.generated.resources.session_summary_mistake
import com.gokova.deutschquest.feature.practice.generated.resources.session_summary_score
import com.gokova.deutschquest.feature.practice.generated.resources.session_summary_title
import org.jetbrains.compose.resources.stringResource

internal const val SESSION_SUMMARY_CARD_TAG = "session_summary_card"

/**
 * The score, per-level split, mistake-category counts (AD-6) and keep-practising chips; the
 * composer hides below it.
 */
@Composable
internal fun SessionSummaryCard(
    summary: SessionSummaryUi,
    keepPractising: KeepPractisingActions,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.extendedColors
    Card(
        modifier = modifier.fillMaxWidth().testTag(SESSION_SUMMARY_CARD_TAG),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceRaised),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(MaterialTheme.spacing.cardPadding)) {
            Text(
                text = stringResource(Res.string.session_summary_title),
                style = MaterialTheme.typography.titleMedium,
            )
            val score =
                stringResource(
                    Res.string.session_summary_score,
                    summary.correctCount,
                    summary.totalCount,
                )
            Text(score, style = MaterialTheme.typography.headlineSmall)
            if (summary.perLevel.isNotEmpty()) {
                val scores =
                    summary.perLevel.map {
                        stringResource(
                            Res.string.session_summary_level,
                            it.level.code,
                            it.correct,
                            it.total,
                        )
                    }
                Text(scores.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
            }
            summary.mistakeCounts.forEach {
                val name = stringResource(it.category.label())
                Text(
                    stringResource(Res.string.session_summary_mistake, name, it.count),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            KeepPractisingChips(keepPractising)
        }
    }
}

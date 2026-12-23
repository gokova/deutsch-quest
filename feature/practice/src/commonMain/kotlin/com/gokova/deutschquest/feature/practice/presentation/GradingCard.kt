package com.gokova.deutschquest.feature.practice.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import com.gokova.deutschquest.core.ui.theme.extendedColors
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.grade_answer
import com.gokova.deutschquest.feature.practice.generated.resources.grade_glyph_correct
import com.gokova.deutschquest.feature.practice.generated.resources.grade_glyph_wrong
import com.gokova.deutschquest.feature.practice.generated.resources.grade_spoken_correct
import com.gokova.deutschquest.feature.practice.generated.resources.grade_spoken_wrong
import com.gokova.deutschquest.feature.practice.generated.resources.grade_spoken_you_wrote
import com.gokova.deutschquest.feature.practice.generated.resources.grade_you_wrote
import org.jetbrains.compose.resources.stringResource

internal const val SESSION_GRADING_CARD_TAG = "session_grading_card"

/** One card per grading turn with a row per item (E01-REQ-09, INV-17). */
@Composable
internal fun GradingCard(
    rows: List<GradeRowUi>,
    modifier: Modifier = Modifier,
) {
    val space = MaterialTheme.spacing
    Card(
        modifier = modifier.fillMaxWidth().testTag(SESSION_GRADING_CARD_TAG),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.extendedColors.surfaceRaised,
            ),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier.padding(space.cardPadding),
            verticalArrangement = Arrangement.spacedBy(space.small),
        ) {
            rows.forEach { GradeRow(it) }
        }
    }
}

@Composable
private fun GradeRow(row: GradeRowUi) {
    val colors = MaterialTheme.extendedColors
    val rowModifier =
        if (row.correct) {
            Modifier
        } else {
            Modifier.clip(MaterialTheme.shapes.small).background(colors.wrongTint)
        }
    val spoken = row.spokenText()
    Row(
        modifier =
            rowModifier
                .fillMaxWidth()
                .clearAndSetSemantics { contentDescription = spoken }
                .padding(MaterialTheme.spacing.cardPadding),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        val glyph =
            if (row.correct) Res.string.grade_glyph_correct else Res.string.grade_glyph_wrong
        Text(
            text = stringResource(glyph),
            color = if (row.correct) colors.correct else colors.wrong,
        )
        GradeDetails(row)
    }
}

/** The one sentence a screen reader reads for a row (EXPERIENCE.md, Accessibility). */
@Composable
private fun GradeRowUi.spokenText(): String {
    if (correct) {
        return stringResource(Res.string.grade_spoken_correct, itemId, correctAnswer, reason)
    }
    val detail =
        if (userAnswer.isBlank()) {
            reason
        } else {
            stringResource(Res.string.grade_spoken_you_wrote, userAnswer, reason)
        }
    val categoryName = category?.let { stringResource(it.label()) }.orEmpty()
    return stringResource(
        Res.string.grade_spoken_wrong,
        itemId,
        correctAnswer,
        detail,
        categoryName,
    )
}

@Composable
private fun GradeDetails(row: GradeRowUi) {
    val colors = MaterialTheme.extendedColors
    Column {
        Text(
            text = stringResource(Res.string.grade_answer, row.itemId, row.correctAnswer),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
        if (!row.correct && row.userAnswer.isNotBlank()) {
            Text(
                text = stringResource(Res.string.grade_you_wrote, row.userAnswer),
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary,
            )
        }
        Text(
            text = row.reason,
            style = MaterialTheme.typography.bodySmall,
            color = if (row.correct) colors.inkSecondary else colors.onWrongTint,
        )
        row.category?.let {
            Text(
                text = stringResource(it.label()),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.wrong,
            )
        }
    }
}

package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.gokova.deutschquest.core.ui.component.ChoiceChip
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.generated.resources.Res
import com.gokova.deutschquest.feature.onboarding.generated.resources.language_name_de
import com.gokova.deutschquest.feature.onboarding.generated.resources.language_name_en
import com.gokova.deutschquest.feature.onboarding.generated.resources.language_name_tr
import org.jetbrains.compose.resources.stringResource

/**
 * A label plus one [ChoiceChip] per [AppLanguage], the selected one shown in `go`/`on-go`
 * (DESIGN.md). Shared by Settings' own tutor-language row and onboarding's languages step,
 * which both read/write the same
 * [com.gokova.deutschquest.feature.onboarding.domain.repository.SettingsRepository] store so
 * they never drift from each other. Each caller passes its own label string, since the two
 * screens keep separate string resources (`settings_tutor_language_label` /
 * `onboarding_tutor_language_label`).
 */
@Composable
internal fun TutorLanguageRow(
    label: String,
    selected: AppLanguage,
    onTutorLanguageSelected: (AppLanguage) -> Unit,
    tagPrefix: String,
) {
    Text(label, style = MaterialTheme.typography.titleMedium)
    FlowRow(
        modifier = Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        AppLanguage.entries.forEach { language ->
            ChoiceChip(
                text = language.code.uppercase(),
                selected = language == selected,
                onClick = { onTutorLanguageSelected(language) },
                contentDescription = stringResource(language.nameRes()),
                modifier = Modifier.testTag(tagPrefix + language.code),
            )
        }
    }
}

private fun AppLanguage.nameRes() =
    when (this) {
        AppLanguage.ENGLISH -> Res.string.language_name_en
        AppLanguage.GERMAN -> Res.string.language_name_de
        AppLanguage.TURKISH -> Res.string.language_name_tr
    }

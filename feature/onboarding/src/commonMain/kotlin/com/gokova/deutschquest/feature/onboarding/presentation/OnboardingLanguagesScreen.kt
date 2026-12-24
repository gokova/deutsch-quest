package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gokova.deutschquest.core.ui.component.GoButton
import com.gokova.deutschquest.core.ui.theme.spacing
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.generated.resources.Res
import com.gokova.deutschquest.feature.onboarding.generated.resources.onboarding_languages_description
import com.gokova.deutschquest.feature.onboarding.generated.resources.onboarding_languages_title
import com.gokova.deutschquest.feature.onboarding.generated.resources.onboarding_next
import com.gokova.deutschquest.feature.onboarding.generated.resources.onboarding_tutor_language_label
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

internal const val ONBOARDING_NEXT_TAG = "onboarding_next"
internal const val ONBOARDING_TUTOR_LANGUAGE_PREFIX_TAG = "onboarding_tutor_language_"

/**
 * Onboarding step 1: languages, with a big Next (EXPERIENCE.md). Stateful: lets the user pick
 * the tutor language (default English), the same store Settings' own row reads/writes, so a
 * change here shows up there too. Next always proceeds regardless of the selection.
 */
@Composable
internal fun OnboardingLanguagesScreen(
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingLanguagesViewModel = koinViewModel(),
) {
    val tutorLanguage by viewModel.tutorLanguage.collectAsStateWithLifecycle()
    OnboardingLanguagesContent(
        tutorLanguage = tutorLanguage,
        onTutorLanguageSelected = viewModel::onTutorLanguageSelected,
        onNext = onNext,
        modifier = modifier,
    )
}

@Composable
fun OnboardingLanguagesContent(
    tutorLanguage: AppLanguage,
    onTutorLanguageSelected: (AppLanguage) -> Unit,
    onNext: () -> Unit,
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
            Text(
                text = stringResource(Res.string.onboarding_languages_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(Res.string.onboarding_languages_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TutorLanguageRow(
                label = stringResource(Res.string.onboarding_tutor_language_label),
                selected = tutorLanguage,
                onTutorLanguageSelected = onTutorLanguageSelected,
                tagPrefix = ONBOARDING_TUTOR_LANGUAGE_PREFIX_TAG,
            )
            GoButton(
                text = stringResource(Res.string.onboarding_next),
                onClick = onNext,
                modifier = Modifier.fillMaxWidth().testTag(ONBOARDING_NEXT_TAG),
            )
        }
    }
}

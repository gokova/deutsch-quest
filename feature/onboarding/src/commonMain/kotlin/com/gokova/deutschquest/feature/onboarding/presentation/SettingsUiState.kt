package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.runtime.Immutable
import com.gokova.deutschquest.feature.onboarding.AppVersion
import com.gokova.deutschquest.feature.onboarding.domain.model.AppLanguage
import com.gokova.deutschquest.feature.onboarding.domain.model.ThemePreference

@Immutable
data class SettingsUiState(
    val tutorLanguage: AppLanguage = AppLanguage.ENGLISH,
    val theme: ThemePreference = ThemePreference.SYSTEM,
    val maskedKey: String? = null,
    val showingRemoveConfirm: Boolean = false,
    val showsInterfaceLanguageRow: Boolean = false,
    val versionName: String = AppVersion.VERSION_NAME,
)

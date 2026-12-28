package com.gokova.deutschquest.feature.practice.presentation

import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.setup_mode_hard
import com.gokova.deutschquest.feature.practice.generated.resources.setup_mode_mixed
import com.gokova.deutschquest.feature.practice.generated.resources.setup_mode_standard
import org.jetbrains.compose.resources.StringResource

internal fun PracticeMode.label(): StringResource =
    when (this) {
        PracticeMode.STANDARD -> Res.string.setup_mode_standard
        PracticeMode.HARD -> Res.string.setup_mode_hard
        PracticeMode.MIXED -> Res.string.setup_mode_mixed
    }

package com.gokova.deutschquest.feature.practice.presentation

import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.model.Level

/** Hoisted callbacks of the stateless [SetupSheetContent]. */
data class SetupActions(
    val onLevel: (Level) -> Unit = {},
    val onCount: (Int) -> Unit = {},
    val onMode: (PracticeMode) -> Unit = {},
    val focus: SetupRowActions = SetupRowActions(),
    val topic: SetupRowActions = SetupRowActions(),
    val onStart: () -> Unit = {},
)

/** One chip row with "Tutor picks" (a null pick) and Custom. */
data class SetupRowActions(
    val onPick: (String?) -> Unit = {},
    val onCustomText: (String) -> Unit = {},
)

/** What a Focus or Topic row shows; a null [selected] without [customText] is "Tutor picks". */
internal data class SetupRowState(
    val chips: List<String>,
    val selected: String?,
    val customText: String?,
)

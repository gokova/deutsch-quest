package com.gokova.deutschquest.feature.practice.domain.model

import com.gokova.deutschquest.core.ai.domain.ReplyGrade
import com.gokova.deutschquest.core.ai.domain.ReplyItem

sealed interface TurnPolicyResult {
    data class Accept(val changes: TurnChanges) : TurnPolicyResult

    /** [rule] names the failed ledger rule (L2 to L7), for the probe's per-rule report. */
    data class Reject(val rule: String) : TurnPolicyResult
}

/** What a committed reply changes on the ledger (AD-3's transaction writes exactly this). */
data class TurnChanges(
    val newItems: List<ReplyItem>,
    val newGrades: List<ReplyGrade>,
    val finished: Boolean,
)

package com.gokova.deutschquest.feature.practice.domain.model

import com.gokova.deutschquest.core.model.Level

/** The item ledger as it stands before validating the next reply (AD-6, AD-22). */
data class LedgerSnapshot(
    val items: List<LedgerItem>,
    val gradedItemIds: Set<String>,
)

data class LedgerItem(
    val id: String,
    val level: Level,
)

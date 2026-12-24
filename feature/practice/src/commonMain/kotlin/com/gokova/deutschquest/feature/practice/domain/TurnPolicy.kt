package com.gokova.deutschquest.feature.practice.domain

import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.feature.practice.domain.model.LedgerSnapshot
import com.gokova.deutschquest.feature.practice.domain.model.TurnChanges
import com.gokova.deutschquest.feature.practice.domain.model.TurnPolicyResult

/**
 * The Lückentext ledger rules (AD-22), applied in order L1 to L9. Pure Kotlin, no I/O: every
 * test in [com.gokova.deutschquest.feature.practice.domain.TurnPolicyTest] proves this in
 * isolation.
 */
class TurnPolicy {
    fun validate(
        ledger: LedgerSnapshot,
        options: SessionOptions,
        reply: TutorReply,
    ): TurnPolicyResult {
        val rejection =
            validateSessionState(ledger, options, reply)
                ?: validateItems(ledger, options, reply)
                ?: validateGrades(ledger, reply)
        if (rejection != null) return rejection

        val allItems = ledger.items.map { it.id } + reply.items.map { it.id }
        val allGraded = ledger.gradedItemIds + reply.grades.map { it.itemId }
        val finished = allItems.size == options.itemCount && allItems.all { it in allGraded }

        return TurnPolicyResult.Accept(
            TurnChanges(
                newItems = reply.items,
                newGrades = reply.cleanedGrades(),
                finished = finished,
            ),
        )
    }

    private fun validateSessionState(
        ledger: LedgerSnapshot,
        options: SessionOptions,
        reply: TutorReply,
    ): TurnPolicyResult.Reject? =
        when {
            options.itemCount <= 0 || options.levels.isEmpty() ->
                TurnPolicyResult.Reject("L2: invalid session options")
            reply.text.isBlank() ->
                TurnPolicyResult.Reject("L1: reply text must not be blank")
            ledger.items.size == options.itemCount &&
                ledger.items.all { it.id in ledger.gradedItemIds } ->
                TurnPolicyResult.Reject("L6: session is already finished")
            else -> null
        }

    /** INV-13: a correct grade carries no mistake category, so a stray one is dropped. */
    private fun TutorReply.cleanedGrades() =
        grades.map { if (it.correct) it.copy(mistakeCategory = null) else it }

    /** L1 to L4: the item-setting reply, or a later reply wrongly trying to set items. */
    private fun validateItems(
        ledger: LedgerSnapshot,
        options: SessionOptions,
        reply: TutorReply,
    ): TurnPolicyResult.Reject? =
        when {
            ledger.items.isEmpty() -> validateNewItems(options, reply)
            reply.items.isNotEmpty() ->
                TurnPolicyResult.Reject("L3: items were already set for this session")
            else -> null
        }

    /** L2 and L4: the exact chosen count of unique items, all within the session's levels. */
    private fun validateNewItems(
        options: SessionOptions,
        reply: TutorReply,
    ): TurnPolicyResult.Reject? {
        val ids = reply.items.map { it.id }
        return when {
            reply.grades.isNotEmpty() ->
                TurnPolicyResult.Reject("L1: the item-setting reply must not grade anything")
            reply.pinned.isBlank() ->
                TurnPolicyResult.Reject("L1: the item-setting reply needs its exercise text")
            reply.items.any { it.id.isBlank() } ->
                TurnPolicyResult.Reject("L2: item id must not be blank")
            reply.items.size != options.itemCount || ids.distinct().size != ids.size ->
                TurnPolicyResult.Reject("L2: expected exactly ${options.itemCount} unique items")
            reply.items.any { it.level !in options.levels } ->
                TurnPolicyResult.Reject("L4: an item level is outside the session's levels")
            else -> null
        }
    }

    /** L5 to L7: checks any grades. A reply without grades is plain chat, such as an answer. */
    private fun validateGrades(
        ledger: LedgerSnapshot,
        reply: TutorReply,
    ): TurnPolicyResult.Reject? {
        if (reply.grades.isEmpty()) return null

        val knownIds = ledger.items.map { it.id }.toSet() + reply.items.map { it.id }
        val gradedIds = reply.grades.map { it.itemId }
        return when {
            gradedIds.any { it !in knownIds } ->
                TurnPolicyResult.Reject("L5: a grade names an item id not in the ledger")
            gradedIds.any { it in ledger.gradedItemIds } ||
                gradedIds.distinct().size != gradedIds.size ->
                TurnPolicyResult.Reject("L6: a grade names an item that already has a grade")
            reply.grades.any {
                it.correctAnswer.isBlank() ||
                    (!it.correct && it.mistakeCategory == null) ||
                    it.reason.isBlank()
            } -> TurnPolicyResult.Reject("L7: missing answer, reason, or mistake category")
            else -> null
        }
    }
}

package com.gokova.deutschquest.feature.practice.domain

import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.ReplyGrade
import com.gokova.deutschquest.core.ai.domain.ReplyItem
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TokenUsage
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.feature.practice.domain.model.LedgerItem
import com.gokova.deutschquest.feature.practice.domain.model.LedgerSnapshot
import com.gokova.deutschquest.feature.practice.domain.model.TurnPolicyResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class TurnPolicyTest {
    private val policy = TurnPolicy()
    private val options =
        SessionOptions(levels = listOf(Level.A1), itemCount = 2, mode = PracticeMode.STANDARD)
    private val emptyLedger = LedgerSnapshot(items = emptyList(), gradedItemIds = emptySet())

    private fun reply(
        items: List<ReplyItem> = emptyList(),
        grades: List<ReplyGrade> = emptyList(),
    ) = TutorReply(
        text = "x",
        pinned = "text",
        topic = "",
        targetWords = emptyList(),
        items = items,
        grades = grades,
        words = emptyList(),
        usage = TokenUsage(0, 0),
    )

    @Test
    fun l1_acceptsExactlyTheChosenCountOfUniqueItems() {
        val result =
            policy.validate(
                emptyLedger,
                options,
                reply(items = listOf(ReplyItem("1", Level.A1), ReplyItem("2", Level.A1))),
            )

        assertIs<TurnPolicyResult.Accept>(result)
        assertEquals(2, result.changes.newItems.size)
        assertTrue(!result.changes.finished)
    }

    @Test
    fun l2_rejectsAnyOtherNumberOfItems() {
        val result =
            policy.validate(
                emptyLedger,
                options,
                reply(items = listOf(ReplyItem("1", Level.A1))),
            )

        assertIs<TurnPolicyResult.Reject>(result)
        assertTrue(result.rule.startsWith("L2"))
    }

    @Test
    fun l2_rejectsMoreItemsThanChosen() {
        val items = listOf("1", "2", "3").map { ReplyItem(it, Level.A1) }

        val result = policy.validate(emptyLedger, options, reply(items = items))

        assertIs<TurnPolicyResult.Reject>(result)
        assertTrue(result.rule.startsWith("L2"))
    }

    @Test
    fun l2_rejectsDuplicateItemIds() {
        val result =
            policy.validate(
                emptyLedger,
                options,
                reply(items = listOf(ReplyItem("1", Level.A1), ReplyItem("1", Level.A1))),
            )

        assertIs<TurnPolicyResult.Reject>(result)
    }

    @Test
    fun l3_rejectsItemsWhenTheLedgerAlreadyHasItems() {
        val ledger =
            LedgerSnapshot(
                items = listOf(LedgerItem("1", Level.A1), LedgerItem("2", Level.A1)),
                gradedItemIds = emptySet(),
            )

        val result =
            policy.validate(
                ledger,
                options,
                reply(items = listOf(ReplyItem("3", Level.A1))),
            )

        assertIs<TurnPolicyResult.Reject>(result)
        assertTrue(result.rule.startsWith("L3"))
    }

    @Test
    fun l4_rejectsAnItemLevelOutsideTheSessionsLevels() {
        val result =
            policy.validate(
                emptyLedger,
                options,
                reply(items = listOf(ReplyItem("1", Level.B1), ReplyItem("2", Level.A1))),
            )

        assertIs<TurnPolicyResult.Reject>(result)
        assertTrue(result.rule.startsWith("L4"))
    }

    @Test
    fun l5_rejectsAGradeForAnUnknownItemId() {
        val ledger =
            LedgerSnapshot(
                items = listOf(LedgerItem("1", Level.A1), LedgerItem("2", Level.A1)),
                gradedItemIds = emptySet(),
            )

        val result = policy.validate(ledger, options, reply(grades = listOf(correctGrade("99"))))

        assertIs<TurnPolicyResult.Reject>(result)
        assertTrue(result.rule.startsWith("L5"))
    }

    @Test
    fun l6_rejectsAGradeForAnAlreadyGradedItem() {
        val ledger =
            LedgerSnapshot(
                items = listOf(LedgerItem("1", Level.A1), LedgerItem("2", Level.A1)),
                gradedItemIds = setOf("1"),
            )

        val result = policy.validate(ledger, options, reply(grades = listOf(correctGrade("1"))))

        assertIs<TurnPolicyResult.Reject>(result)
        assertTrue(result.rule.startsWith("L6"))
    }

    @Test
    fun l6_rejectsTwoGradesInOneReplyNamingTheSameItem() {
        val ledger =
            LedgerSnapshot(
                items = listOf(LedgerItem("1", Level.A1), LedgerItem("2", Level.A1)),
                gradedItemIds = emptySet(),
            )

        val result =
            policy.validate(
                ledger,
                options,
                reply(grades = listOf(correctGrade("1"), correctGrade("1"))),
            )

        assertIs<TurnPolicyResult.Reject>(result)
        assertTrue(result.rule.startsWith("L6"))
    }

    @Test
    fun l7_rejectsAWrongGradeWithNoMistakeCategory() {
        val ledger =
            LedgerSnapshot(items = listOf(LedgerItem("1", Level.A1)), gradedItemIds = emptySet())
        val wrongNoCategory =
            ReplyGrade(
                "1",
                correct = false,
                score = null,
                correctAnswer = "a",
                userAnswer = "b",
                reason = "why",
                mistakeCategory = null,
            )

        val result = policy.validate(ledger, options, reply(grades = listOf(wrongNoCategory)))

        assertIs<TurnPolicyResult.Reject>(result)
        assertTrue(result.rule.startsWith("L7"))
    }

    @Test
    fun l7_rejectsAGradeWithAnEmptyReason() {
        val ledger =
            LedgerSnapshot(items = listOf(LedgerItem("1", Level.A1)), gradedItemIds = emptySet())
        val blankReason =
            ReplyGrade(
                "1",
                correct = true,
                score = null,
                correctAnswer = "a",
                userAnswer = "a",
                reason = "",
                mistakeCategory = null,
            )

        val result = policy.validate(ledger, options, reply(grades = listOf(blankReason)))

        assertIs<TurnPolicyResult.Reject>(result)
        assertTrue(result.rule.startsWith("L7"))
    }

    @Test
    fun l8_acceptsGradingSomeOfTheOpenItems_sessionStaysOpen() {
        val ledger =
            LedgerSnapshot(
                items = listOf(LedgerItem("1", Level.A1), LedgerItem("2", Level.A1)),
                gradedItemIds = emptySet(),
            )

        val result = policy.validate(ledger, options, reply(grades = listOf(correctGrade("1"))))

        assertIs<TurnPolicyResult.Accept>(result)
        assertTrue(!result.changes.finished)
    }

    @Test
    fun l9_marksFinishedWhenEveryItemIsGradedAfterThisCommit() {
        val ledger =
            LedgerSnapshot(
                items = listOf(LedgerItem("1", Level.A1), LedgerItem("2", Level.A1)),
                gradedItemIds = setOf("1"),
            )

        val result = policy.validate(ledger, options, reply(grades = listOf(correctGrade("2"))))

        assertIs<TurnPolicyResult.Accept>(result)
        assertTrue(result.changes.finished)
    }

    @Test
    fun l1_rejectsGradesOnTheItemSettingReply() {
        val items = listOf(ReplyItem("1", Level.A1), ReplyItem("2", Level.A1))

        val result = policy.validate(emptyLedger, options, reply(items, listOf(correctGrade("1"))))

        assertIs<TurnPolicyResult.Reject>(result)
    }

    @Test
    fun l1_rejectsAnItemSettingReplyWithoutItsExerciseText() {
        val items = listOf(ReplyItem("1", Level.A1), ReplyItem("2", Level.A1))

        val result = policy.validate(emptyLedger, options, reply(items).copy(pinned = " "))

        assertIs<TurnPolicyResult.Reject>(result)
    }

    @Test
    fun aCategoryOnACorrectGrade_isDropped() {
        val ledger =
            LedgerSnapshot(items = listOf(LedgerItem("1", Level.A1)), gradedItemIds = emptySet())
        val grade = correctGrade("1").copy(mistakeCategory = MistakeCategory.OTHER)

        val result = policy.validate(ledger, options, reply(grades = listOf(grade)))

        assertIs<TurnPolicyResult.Accept>(result)
        assertEquals(
            null,
            result.changes.newGrades
                .single()
                .mistakeCategory,
        )
    }

    @Test
    fun rejectsBlankTextAndIdsAndFinishedLedger_butAcceptsChatWithoutGrades() {
        val ledger =
            LedgerSnapshot(items = listOf(LedgerItem("1", Level.A1)), gradedItemIds = emptySet())
        assertIs<TurnPolicyResult.Reject>(
            policy.validate(
                ledger,
                options,
                reply(grades = listOf(correctGrade("1"))).copy(text = "  "),
            ),
        )
        assertIs<TurnPolicyResult.Reject>(
            policy.validate(
                emptyLedger,
                options,
                reply(items = listOf(ReplyItem(" ", Level.A1), ReplyItem("2", Level.A1))),
            ),
        )
        assertIs<TurnPolicyResult.Reject>(
            policy.validate(
                ledger,
                options,
                reply(grades = listOf(correctGrade("1").copy(correctAnswer = " "))),
            ),
        )
        assertIs<TurnPolicyResult.Accept>(policy.validate(ledger, options, reply()))

        val finishedLedger =
            LedgerSnapshot(
                items = listOf(LedgerItem("1", Level.A1), LedgerItem("2", Level.A1)),
                gradedItemIds = setOf("1", "2"),
            )
        assertIs<TurnPolicyResult.Reject>(
            policy.validate(finishedLedger, options, reply(grades = listOf(correctGrade("1")))),
        )
    }

    @Test
    fun multiLevel8ItemOpening_acceptsBothSessionLevels() {
        val mixed =
            SessionOptions(listOf(Level.A2, Level.B1), itemCount = 8, mode = PracticeMode.HARD)
        val items = (1..8).map { ReplyItem(it.toString(), if (it <= 4) Level.A2 else Level.B1) }

        val result = policy.validate(emptyLedger, mixed, reply(items = items))

        assertIs<TurnPolicyResult.Accept>(result)
        assertEquals(8, result.changes.newItems.size)
    }

    @Test
    fun eightItemSession_rejects7Or9Items_andFinishesOnlyAfter5Then3Grades() {
        val eightOptions =
            SessionOptions(listOf(Level.A1), itemCount = 8, mode = PracticeMode.STANDARD)
        val seven = (1..7).map { ReplyItem(it.toString(), Level.A1) }
        val nine = (1..9).map { ReplyItem(it.toString(), Level.A1) }
        assertIs<TurnPolicyResult.Reject>(policy.validate(emptyLedger, eightOptions, reply(seven)))
        assertIs<TurnPolicyResult.Reject>(policy.validate(emptyLedger, eightOptions, reply(nine)))

        val ledgerAfterOpening =
            LedgerSnapshot(
                items = (1..8).map { LedgerItem(it.toString(), Level.A1) },
                gradedItemIds = emptySet(),
            )
        val firstFive =
            policy.validate(
                ledgerAfterOpening,
                eightOptions,
                reply(grades = (1..5).map { correctGrade(it.toString()) }),
            )
        assertIs<TurnPolicyResult.Accept>(firstFive)
        assertTrue(!firstFive.changes.finished)

        val ledgerAfterFive =
            ledgerAfterOpening.copy(gradedItemIds = (1..5).map { it.toString() }.toSet())
        val lastThree =
            policy.validate(
                ledgerAfterFive,
                eightOptions,
                reply(grades = (6..8).map { correctGrade(it.toString()) }),
            )
        assertIs<TurnPolicyResult.Accept>(lastThree)
        assertTrue(lastThree.changes.finished)
    }

    @Test
    fun validateSessionState_doesNotTreatUnmatchedGradedIdAsFinished() {
        val unmatchedLedger =
            LedgerSnapshot(
                items = listOf(LedgerItem("1", Level.A1), LedgerItem("2", Level.A1)),
                gradedItemIds = setOf("1", "99"),
            )

        val result =
            policy.validate(unmatchedLedger, options, reply(grades = listOf(correctGrade("2"))))

        assertIs<TurnPolicyResult.Accept>(result)
    }

    private fun correctGrade(itemId: String) =
        ReplyGrade(
            itemId,
            correct = true,
            score = null,
            correctAnswer = "a",
            userAnswer = "a",
            reason = "ok",
            mistakeCategory = null,
        )
}

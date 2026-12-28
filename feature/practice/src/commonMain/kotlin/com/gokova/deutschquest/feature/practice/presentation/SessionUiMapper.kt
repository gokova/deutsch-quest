package com.gokova.deutschquest.feature.practice.presentation

import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import com.gokova.deutschquest.feature.practice.domain.model.GradedItemRecord
import com.gokova.deutschquest.feature.practice.domain.model.SessionSnapshot

internal fun SessionSnapshot.toContent(): SessionUiState.Content =
    SessionUiState.Content(
        pinnedText = pinnedText,
        messages =
            messages.map { message ->
                ChatMessageUi(
                    fromUser = message.role == TutorTurnRole.USER,
                    text = message.text,
                    grades = message.grades.map { it.toRow() },
                )
            },
        isSending = false,
        isFinished = isFinished,
        summary = if (isFinished) toSummary() else null,
        // AD-18: a stored answer with no reply offers Retry and is never resent by itself.
        failure =
            SessionFailure.NO_REPLY.takeIf {
                !isFinished && messages.lastOrNull()?.role == TutorTurnRole.USER
            },
    )

private fun GradedItemRecord.toRow() =
    GradeRowUi(itemId, correct, correctAnswer, userAnswer, reason, mistakeCategory)

private fun SessionSnapshot.toSummary(): SessionSummaryUi {
    val perLevel =
        grades
            .groupBy { it.level }
            .entries
            .sortedByDescending { it.key.ordinal }
            .map { (level, forLevel) ->
                LevelScoreUi(level, forLevel.count { it.correct }, forLevel.size)
            }
    val mistakeCounts =
        grades
            .filter { !it.correct }
            .mapNotNull { it.mistakeCategory }
            .groupingBy { it }
            .eachCount()
            .map { (category, count) -> MistakeCountUi(category, count) }
            .sortedWith(
                compareByDescending<MistakeCountUi> { it.count }.thenBy { it.category.ordinal },
            )
    return SessionSummaryUi(
        correctCount = grades.count { it.correct },
        totalCount = grades.size,
        perLevel = if (options.levels.size > 1) perLevel else emptyList(),
        mistakeCounts = mistakeCounts,
    )
}

/** The sent answer shows at once; a repeat of an unanswered one is not shown twice. */
internal fun SessionUiState.Content.withPendingAnswer(answer: String): SessionUiState.Content {
    val pending = ChatMessageUi(fromUser = true, text = answer)
    val shown = if (messages.lastOrNull() == pending) messages else messages + pending
    return copy(messages = shown, isSending = true, failure = null, unsentAnswer = null)
}

/** The turn is over without a reply to show; [failure] says why. */
internal fun SessionUiState.Content.afterFailure(
    failure: SessionFailure?,
    unsentAnswer: String?,
): SessionUiState.Content =
    copy(isSending = false, failure = failure, unsentAnswer = unsentAnswer)

internal fun SessionUiState.Content.endsWithAnswer(answer: String): Boolean =
    messages.lastOrNull() == ChatMessageUi(fromUser = true, text = answer)

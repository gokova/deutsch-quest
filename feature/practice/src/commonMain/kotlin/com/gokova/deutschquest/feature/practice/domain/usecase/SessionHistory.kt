package com.gokova.deutschquest.feature.practice.domain.usecase

import com.gokova.deutschquest.core.ai.domain.TutorTurn
import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import com.gokova.deutschquest.feature.practice.domain.model.SessionSnapshot

/**
 * The stored chat, with the exercise attached to the tutor's first turn: only the reply's
 * chat text is stored as a message, so without this the tutor could not see the blanks,
 * the word bank or which items are still open when it grades.
 */
internal fun SessionSnapshot.toHistory(): List<TutorTurn> {
    // An answer replaced by a newer one before any reply is not sent: it may be what was blocked.
    val sent =
        messages.filterIndexed { index, message ->
            message.role != TutorTurnRole.USER ||
                messages.getOrNull(index + 1)?.role != TutorTurnRole.USER
        }
    val exerciseTurn = sent.indexOfFirst { it.role == TutorTurnRole.TUTOR }
    if (exerciseTurn < 0 && items.isNotEmpty()) {
        return listOf(TutorTurn(TutorTurnRole.TUTOR, exerciseContext())) +
            sent.map { TutorTurn(it.role, it.text) }
    }
    return sent.mapIndexed { index, message ->
        val text =
            if (index == exerciseTurn) {
                "${message.text}\n\n${exerciseContext()}"
            } else {
                message.text
            }
        TutorTurn(message.role, text)
    }
}

private fun SessionSnapshot.exerciseContext(): String {
    val graded = grades.map { it.itemId }.toSet()
    val open = items.map { it.id }.filterNot { it in graded }
    return "Exercise:\n$pinnedText\n\n" +
        "Item ids still open: ${open.joinToString().ifEmpty { "none" }}.\n" +
        "Item ids already graded: ${graded.joinToString().ifEmpty { "none" }}."
}

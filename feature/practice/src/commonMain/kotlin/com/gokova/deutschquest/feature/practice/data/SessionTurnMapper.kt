package com.gokova.deutschquest.feature.practice.data

import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.database.entity.SessionEntity
import com.gokova.deutschquest.feature.practice.domain.model.SessionStatus
import com.gokova.deutschquest.feature.practice.domain.model.TurnChanges

/** The Session row after an accepted turn: status, exercise, totals and times. */
internal fun SessionEntity.withTurnApplied(
    reply: TutorReply,
    changes: TurnChanges,
    now: Long,
): SessionEntity {
    val setsItems = changes.newItems.isNotEmpty()
    val sanitizedWords =
        reply.targetWords
            .map { it.replace(Regex("[\\r\\n]+"), " ").trim() }
            .filter { it.isNotEmpty() }
            .joinToString(WORD_SEPARATOR)
    return copy(
        status = if (changes.finished) SessionStatus.FINISHED.toColumn() else status,
        topic = if (setsItems) reply.topic.ifBlank { topic } else topic,
        targetWords = if (setsItems) sanitizedWords.ifBlank { targetWords } else targetWords,
        pinnedText = if (setsItems) reply.pinned.ifBlank { pinnedText } else pinnedText,
        firstQuestionAt = firstQuestionAt ?: now.takeIf { setsItems },
        finishedAt = if (changes.finished) now else finishedAt,
        inputTokens = inputTokens + reply.usage.inputTokens,
        outputTokens = outputTokens + reply.usage.outputTokens,
    )
}

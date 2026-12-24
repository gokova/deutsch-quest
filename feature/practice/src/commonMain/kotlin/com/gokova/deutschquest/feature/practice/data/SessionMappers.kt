package com.gokova.deutschquest.feature.practice.data

import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import com.gokova.deutschquest.core.database.entity.ExerciseItemEntity
import com.gokova.deutschquest.core.database.entity.GradedAnswerEntity
import com.gokova.deutschquest.core.database.entity.MessageEntity
import com.gokova.deutschquest.core.database.entity.SessionEntity
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.feature.practice.domain.model.GradedItemRecord
import com.gokova.deutschquest.feature.practice.domain.model.LedgerItem
import com.gokova.deutschquest.feature.practice.domain.model.SessionMessage
import com.gokova.deutschquest.feature.practice.domain.model.SessionSnapshot
import com.gokova.deutschquest.feature.practice.domain.model.SessionStatus

private const val LEVEL_SEPARATOR = ","

/** Word forms contain commas ("der Tisch, -e"), so target words are stored one per line. */
internal const val WORD_SEPARATOR = "\n"

internal fun List<Level>.toColumn(): String = joinToString(LEVEL_SEPARATOR) { it.code }

internal fun String.toLevels(): List<Level> =
    split(LEVEL_SEPARATOR).filter { it.isNotBlank() }.mapNotNull { Level.fromCode(it) }

internal fun SessionStatus.toColumn(): String = name

internal fun String.toSessionStatus(): SessionStatus = SessionStatus.valueOf(this)

internal fun PracticeMode.toColumn(): String = name

internal fun String.toPracticeMode(): PracticeMode = PracticeMode.valueOf(this)

internal fun TutorTurnRole.toColumn(): String = name

internal fun String.toTutorTurnRole(): TutorTurnRole = TutorTurnRole.valueOf(this)

internal fun toSessionSnapshot(
    session: SessionEntity,
    messages: List<MessageEntity>,
    items: List<ExerciseItemEntity>,
    grades: List<GradedAnswerEntity>,
): SessionSnapshot {
    val itemLevelById = items.associate { it.itemId to (Level.fromCode(it.level) ?: Level.A1) }
    val recordsByMessageId =
        grades.groupBy({ it.messageId }) { it.toRecord(itemLevelById[it.itemId] ?: Level.A1) }
    return SessionSnapshot(
        id = session.id,
        exerciseType = ExerciseType.fromCode(session.exerciseType) ?: ExerciseType.LUECKENTEXT,
        status = session.status.toSessionStatus(),
        options =
            SessionOptions(
                levels = session.levels.toLevels(),
                itemCount = session.itemCount,
                mode = session.mode.toPracticeMode(),
            ),
        tutorLanguage = TutorLanguage.fromCode(session.tutorLanguage) ?: TutorLanguage.ENGLISH,
        pinnedText = session.pinnedText,
        messages =
            messages.map {
                SessionMessage(
                    it.role.toTutorTurnRole(),
                    it.text,
                    recordsByMessageId[it.id].orEmpty(),
                )
            },
        items = items.map { LedgerItem(it.itemId, itemLevelById.getValue(it.itemId)) },
        grades = grades.map { it.toRecord(itemLevelById[it.itemId] ?: Level.A1) },
    )
}

private fun GradedAnswerEntity.toRecord(level: Level): GradedItemRecord =
    GradedItemRecord(
        itemId = itemId,
        level = level,
        correct = correct,
        correctAnswer = correctAnswer,
        userAnswer = userAnswer,
        reason = reason,
        mistakeCategory = mistakeCategory?.let { MistakeCategory.fromCode(it) },
    )

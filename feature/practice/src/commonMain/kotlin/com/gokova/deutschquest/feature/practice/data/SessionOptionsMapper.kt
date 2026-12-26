package com.gokova.deutschquest.feature.practice.data

import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.database.entity.SessionEntity
import com.gokova.deutschquest.core.model.Level

internal fun SessionEntity.toOptions(): SessionOptions =
    SessionOptions(
        levels = levels.toLevels().ifEmpty { listOf(Level.A1) },
        itemCount = itemCount,
        mode = mode.toPracticeMode(),
        focus = focus,
        topic = topicChoice,
        harder = harder,
    )

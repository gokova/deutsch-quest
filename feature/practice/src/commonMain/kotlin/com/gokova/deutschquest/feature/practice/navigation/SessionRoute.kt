package com.gokova.deutschquest.feature.practice.navigation

import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.model.Level
import kotlinx.serialization.Serializable

private const val LEVEL_SEPARATOR = ","

/** One Lückentext session with the options it starts with. */
@Serializable
data class SessionRoute(
    val levels: String,
    val itemCount: Int,
    val mode: String,
    val focus: String?,
    val topic: String?,
    val harder: Boolean,
)

internal fun SessionOptions.toRoute(): SessionRoute =
    SessionRoute(
        levels = levels.joinToString(LEVEL_SEPARATOR) { it.code },
        itemCount = itemCount,
        mode = mode.name,
        focus = focus,
        topic = topic,
        harder = harder,
    )

internal fun SessionRoute.toOptions(): SessionOptions =
    SessionOptions(
        levels = levels.split(LEVEL_SEPARATOR).mapNotNull { Level.fromCode(it) },
        itemCount = itemCount,
        mode = PracticeMode.valueOf(mode),
        focus = focus,
        topic = topic,
        harder = harder,
    )

package com.gokova.deutschquest.feature.practice.domain.model

/** [leftAnother] is true when this start moved an ACTIVE session to Left. */
data class CreatedSession(
    val id: Long,
    val leftAnother: Boolean,
)

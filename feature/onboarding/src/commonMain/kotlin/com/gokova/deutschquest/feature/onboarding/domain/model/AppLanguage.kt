package com.gokova.deutschquest.feature.onboarding.domain.model

/** A language DeutschQuest can show its interface in, or have the tutor explain things in. */
enum class AppLanguage(
    val code: String,
) {
    ENGLISH("en"),
    GERMAN("de"),
    TURKISH("tr"),
}

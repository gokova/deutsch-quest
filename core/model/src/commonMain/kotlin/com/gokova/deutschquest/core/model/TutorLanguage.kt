package com.gokova.deutschquest.core.model

/** The language the tutor replies in, chosen in onboarding or Settings. */
enum class TutorLanguage(val code: String, val displayName: String) {
    ENGLISH("ENGLISH", "English"),
    GERMAN("GERMAN", "German"),
    TURKISH("TURKISH", "Turkish"),
    ;

    companion object {
        fun fromCode(code: String): TutorLanguage? = entries.firstOrNull { it.code == code }
    }
}

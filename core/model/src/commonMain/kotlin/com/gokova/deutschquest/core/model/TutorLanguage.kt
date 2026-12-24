package com.gokova.deutschquest.core.model

/** The language the tutor replies in. Only English ships in E01 (INV-15); story 2 adds the rest. */
enum class TutorLanguage(val code: String, val displayName: String) {
    ENGLISH("ENGLISH", "English"),
    ;

    companion object {
        fun fromCode(code: String): TutorLanguage? = entries.firstOrNull { it.code == code }
    }
}

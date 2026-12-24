package com.gokova.deutschquest.core.model

/** One of the v1 exercise types. Only Lückentext ships in E01. */
enum class ExerciseType(val code: String) {
    LUECKENTEXT("LUECKENTEXT"),
    ;

    companion object {
        fun fromCode(code: String): ExerciseType? = entries.firstOrNull { it.code == code }
    }
}

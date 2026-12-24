package com.gokova.deutschquest.core.model

/** A CEFR level. A session holds one level or two neighbouring levels (e.g. A2+B1). */
enum class Level(val code: String) {
    A1("A1"),
    A2("A2"),
    B1("B1"),
    B2("B2"),
    ;

    companion object {
        /** Null for a code outside the fixed set, so callers decide how to treat it. */
        fun fromCode(code: String): Level? = entries.firstOrNull { it.code == code }
    }
}

package com.gokova.deutschquest.core.model

/** Completes a word's merge key alongside its normal form (AD-3). */
enum class WordClass(val code: String) {
    NOUN("NOUN"),
    VERB("VERB"),
    ADJECTIVE("ADJECTIVE"),
    ADVERB("ADVERB"),
    PREPOSITION("PREPOSITION"),
    CONJUNCTION("CONJUNCTION"),
    PRONOUN("PRONOUN"),
    ARTICLE("ARTICLE"),
    NUMERAL("NUMERAL"),
    INTERJECTION("INTERJECTION"),
    OTHER("OTHER"),
    ;

    companion object {
        fun fromCode(code: String): WordClass? = entries.firstOrNull { it.code == code }
    }
}

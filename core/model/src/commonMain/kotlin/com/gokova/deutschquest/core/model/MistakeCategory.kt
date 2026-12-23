package com.gokova.deutschquest.core.model

/**
 * One entry of the PRD's fixed mistake list (INV-13). A wrong grade carries exactly one of
 * these; a correct grade carries none.
 */
enum class MistakeCategory(val code: String) {
    GENDER_AND_ARTICLES("GENDER_AND_ARTICLES"),
    CASE_ENDINGS("CASE_ENDINGS"),
    ADJECTIVE_ENDINGS("ADJECTIVE_ENDINGS"),
    PREPOSITIONS_AND_CASE("PREPOSITIONS_AND_CASE"),
    VERB_CONJUGATION("VERB_CONJUGATION"),
    TENSE_AND_AUXILIARIES("TENSE_AND_AUXILIARIES"),
    WORD_ORDER("WORD_ORDER"),
    SEPARABLE_VERBS("SEPARABLE_VERBS"),
    PASSIVE("PASSIVE"),
    KONJUNKTIV("KONJUNKTIV"),
    CONNECTORS_AND_CLAUSES("CONNECTORS_AND_CLAUSES"),
    PLURAL_FORMS("PLURAL_FORMS"),
    SPELLING_AND_CAPITALS("SPELLING_AND_CAPITALS"),
    WORD_CHOICE_AND_COLLOCATIONS("WORD_CHOICE_AND_COLLOCATIONS"),
    READING_COMPREHENSION("READING_COMPREHENSION"),
    OTHER("OTHER"),
    ;

    companion object {
        fun fromCode(code: String): MistakeCategory? = entries.firstOrNull { it.code == code }
    }
}

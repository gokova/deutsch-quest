package com.gokova.deutschquest.feature.practice.presentation

import com.gokova.deutschquest.core.model.MistakeCategory
import com.gokova.deutschquest.feature.practice.generated.resources.Res
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_adjective_endings
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_case_endings
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_connectors_and_clauses
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_gender_and_articles
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_konjunktiv
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_other
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_passive
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_plural_forms
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_prepositions_and_case
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_reading_comprehension
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_separable_verbs
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_spelling_and_capitals
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_tense_and_auxiliaries
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_verb_conjugation
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_word_choice_and_collocations
import com.gokova.deutschquest.feature.practice.generated.resources.mistake_word_order
import org.jetbrains.compose.resources.StringResource

private val labels: Map<MistakeCategory, StringResource> =
    mapOf(
        MistakeCategory.GENDER_AND_ARTICLES to Res.string.mistake_gender_and_articles,
        MistakeCategory.CASE_ENDINGS to Res.string.mistake_case_endings,
        MistakeCategory.ADJECTIVE_ENDINGS to Res.string.mistake_adjective_endings,
        MistakeCategory.PREPOSITIONS_AND_CASE to Res.string.mistake_prepositions_and_case,
        MistakeCategory.VERB_CONJUGATION to Res.string.mistake_verb_conjugation,
        MistakeCategory.TENSE_AND_AUXILIARIES to Res.string.mistake_tense_and_auxiliaries,
        MistakeCategory.WORD_ORDER to Res.string.mistake_word_order,
        MistakeCategory.SEPARABLE_VERBS to Res.string.mistake_separable_verbs,
        MistakeCategory.PASSIVE to Res.string.mistake_passive,
        MistakeCategory.KONJUNKTIV to Res.string.mistake_konjunktiv,
        MistakeCategory.CONNECTORS_AND_CLAUSES to Res.string.mistake_connectors_and_clauses,
        MistakeCategory.PLURAL_FORMS to Res.string.mistake_plural_forms,
        MistakeCategory.SPELLING_AND_CAPITALS to Res.string.mistake_spelling_and_capitals,
        MistakeCategory.WORD_CHOICE_AND_COLLOCATIONS to
            Res.string.mistake_word_choice_and_collocations,
        MistakeCategory.READING_COMPREHENSION to Res.string.mistake_reading_comprehension,
        MistakeCategory.OTHER to Res.string.mistake_other,
    )

internal fun MistakeCategory.label(): StringResource = labels.getValue(this)

package com.gokova.deutschquest.feature.practice.domain

import com.gokova.deutschquest.core.model.TutorLanguage

/** The tutor language chosen in onboarding or Settings; `:shared` supplies it. */
fun interface TutorLanguageSource {
    suspend fun current(): TutorLanguage
}

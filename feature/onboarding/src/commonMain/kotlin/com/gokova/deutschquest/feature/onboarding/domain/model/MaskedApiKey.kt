package com.gokova.deutschquest.feature.onboarding.domain.model

/** A stored key that is safe to show: bullets, plus the last four characters of a long key. */
data class MaskedApiKey(
    val display: String,
) {
    companion object {
        private const val BULLETS = "••••••••"
        private const val VISIBLE_TAIL = 4
        private const val MIN_LENGTH_FOR_TAIL = 12

        fun of(key: String): MaskedApiKey =
            if (key.length >= MIN_LENGTH_FOR_TAIL) {
                MaskedApiKey(BULLETS + key.takeLast(VISIBLE_TAIL))
            } else {
                MaskedApiKey(BULLETS)
            }
    }
}

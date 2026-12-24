package com.gokova.deutschquest.feature.onboarding.domain.repository

import com.gokova.deutschquest.feature.onboarding.domain.model.MaskedApiKey
import kotlinx.coroutines.flow.Flow

interface ApiKeyRepository {
    /** Emits the masked stored key, or null when none is stored. Re-emits after each save. */
    fun observeMasked(): Flow<MaskedApiKey?>

    /** Stores [key], replacing any earlier key. */
    suspend fun save(key: String)

    /** Removes the stored key. Does nothing when none is stored. */
    suspend fun remove()
}

package com.gokova.deutschquest.navigation.fake

import com.gokova.deutschquest.feature.onboarding.domain.model.MaskedApiKey
import com.gokova.deutschquest.feature.onboarding.domain.repository.ApiKeyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class FakeApiKeyRepository(
    storedKey: String? = null,
    private val failOnRead: Boolean = false,
) : ApiKeyRepository {
    private val key = MutableStateFlow(storedKey)

    override fun observeMasked(): Flow<MaskedApiKey?> =
        if (failOnRead) {
            flow { throw IllegalStateException("store unavailable") }
        } else {
            key.map { it?.takeIf { value -> value.isNotBlank() }?.let(MaskedApiKey::of) }
        }

    override suspend fun save(key: String) {
        this.key.value = key
    }
}

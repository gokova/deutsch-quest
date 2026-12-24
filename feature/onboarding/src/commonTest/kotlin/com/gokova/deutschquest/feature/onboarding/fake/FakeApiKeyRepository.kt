package com.gokova.deutschquest.feature.onboarding.fake

import com.gokova.deutschquest.feature.onboarding.domain.model.MaskedApiKey
import com.gokova.deutschquest.feature.onboarding.domain.repository.ApiKeyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeApiKeyRepository(
    storedKey: String? = null,
    var failOnSave: Boolean = false,
) : ApiKeyRepository {
    private val key = MutableStateFlow(storedKey)
    val savedKeys = mutableListOf<String>()

    override fun observeMasked(): Flow<MaskedApiKey?> =
        key.map { it?.takeIf { value -> value.isNotBlank() }?.let(MaskedApiKey::of) }

    override suspend fun save(key: String) {
        if (failOnSave) throw IllegalStateException("store unavailable")
        savedKeys += key
        this.key.value = key
    }

    override suspend fun remove() {
        key.value = null
    }
}

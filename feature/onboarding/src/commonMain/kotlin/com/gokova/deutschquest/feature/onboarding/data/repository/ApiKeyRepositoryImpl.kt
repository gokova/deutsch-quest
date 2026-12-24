package com.gokova.deutschquest.feature.onboarding.data.repository

import com.gokova.deutschquest.core.security.ApiKeyStore
import com.gokova.deutschquest.feature.onboarding.domain.model.MaskedApiKey
import com.gokova.deutschquest.feature.onboarding.domain.repository.ApiKeyRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class ApiKeyRepositoryImpl(
    private val store: ApiKeyStore,
) : ApiKeyRepository {
    private val saves = MutableStateFlow(0)

    override fun observeMasked(): Flow<MaskedApiKey?> =
        saves.map { loadMasked() }

    override suspend fun save(key: String) {
        store.save(key)
        saves.update { it + 1 }
    }

    override suspend fun remove() {
        store.clear()
        saves.update { it + 1 }
    }

    /** An unreadable store counts as "no key", so every screen reacts to it the same way. */
    private suspend fun loadMasked(): MaskedApiKey? =
        try {
            store.load()?.takeIf { it.isNotBlank() }?.let(MaskedApiKey::of)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (@Suppress("TooGenericExceptionCaught") _: Exception) {
            null
        }
}

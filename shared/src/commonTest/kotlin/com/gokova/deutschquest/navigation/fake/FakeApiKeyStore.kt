package com.gokova.deutschquest.navigation.fake

import com.gokova.deutschquest.core.security.ApiKeyStore

class FakeApiKeyStore(
    private var stored: String? = null,
    private val failOnClear: Boolean = false,
) : ApiKeyStore {
    override suspend fun load(): String? = stored

    override suspend fun save(key: String) {
        stored = key
    }

    override suspend fun clear() {
        check(!failOnClear) { "keystore unavailable" }
        stored = null
    }
}

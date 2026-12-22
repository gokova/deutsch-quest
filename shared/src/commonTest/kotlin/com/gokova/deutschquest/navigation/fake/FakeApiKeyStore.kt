package com.gokova.deutschquest.navigation.fake

import com.gokova.deutschquest.core.security.ApiKeyStore

class FakeApiKeyStore(
    private var stored: String? = null,
) : ApiKeyStore {
    override suspend fun load(): String? = stored

    override suspend fun save(key: String) {
        stored = key
    }

    override suspend fun clear() {
        stored = null
    }
}

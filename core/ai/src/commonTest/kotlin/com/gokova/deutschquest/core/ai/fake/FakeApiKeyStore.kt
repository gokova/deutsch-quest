package com.gokova.deutschquest.core.ai.fake

import com.gokova.deutschquest.core.security.ApiKeyStore

class FakeApiKeyStore(private var key: String? = "test-key") : ApiKeyStore {
    override suspend fun load(): String? = key

    override suspend fun save(key: String) {
        this.key = key
    }

    override suspend fun clear() {
        key = null
    }
}

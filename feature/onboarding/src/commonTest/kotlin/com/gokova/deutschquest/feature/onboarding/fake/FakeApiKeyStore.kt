package com.gokova.deutschquest.feature.onboarding.fake

import com.gokova.deutschquest.core.security.ApiKeyStore

class FakeApiKeyStore(
    var stored: String? = null,
    private val failOnLoad: Boolean = false,
    private val failOnSave: Boolean = false,
    private val failOnClear: Boolean = false,
) : ApiKeyStore {
    override suspend fun load(): String? {
        check(!failOnLoad) { "store unavailable" }
        return stored
    }

    override suspend fun save(key: String) {
        check(!failOnSave) { "store unavailable" }
        stored = key
    }

    override suspend fun clear() {
        check(!failOnClear) { "store unavailable" }
        stored = null
    }
}

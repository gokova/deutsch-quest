package com.gokova.deutschquest.feature.practice

import com.gokova.deutschquest.core.security.ApiKeyStore

/** The live tests' key from the environment; they only ever read it. */
internal class FixedKeyStore(
    private val key: String,
) : ApiKeyStore {
    override suspend fun load(): String = key

    override suspend fun save(key: String) = Unit

    override suspend fun clear() = Unit
}

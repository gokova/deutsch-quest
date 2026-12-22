package com.gokova.deutschquest.core.security

import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

class KeychainApiKeyStoreTest : ApiKeyStoreContract() {
    // The simulator Keychain outlives a test, so every test starts and ends with it empty.
    @BeforeTest
    fun emptyKeychainBefore() = runTest { createStore().clear() }

    @AfterTest
    fun emptyKeychainAfter() = runTest { createStore().clear() }

    override fun createStore(): ApiKeyStore = KeychainApiKeyStore()
}

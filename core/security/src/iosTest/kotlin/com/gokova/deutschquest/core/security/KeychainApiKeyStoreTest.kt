@file:OptIn(ExperimentalForeignApi::class)

package com.gokova.deutschquest.core.security

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.test.runTest
import platform.CoreFoundation.CFDictionaryAddValue
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFRetain
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanTrue
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSUserDefaults
import platform.Security.SecItemCopyMatching
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecReturnAttributes
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class KeychainApiKeyStoreTest : ApiKeyStoreContract() {
    // The simulator Keychain outlives a test, so every test starts and ends with it empty.
    @BeforeTest
    fun emptyKeychainBefore() = runTest { createStore().clear() }

    @AfterTest
    fun emptyKeychainAfter() = runTest { createStore().clear() }

    override fun createStore(): ApiKeyStore = KeychainApiKeyStore()

    @Test
    fun load_afterAReinstall_forgetsTheEarlierKey() =
        runTest {
            createStore().save("abc123-first-key")
            // Deleting the app removes its user defaults and leaves the Keychain item.
            NSUserDefaults.standardUserDefaults.removeObjectForKey(
                KeychainApiKeyStore.INSTALL_MARKER,
            )

            assertNull(createStore().load())
        }

    @Test
    fun savedItem_staysOnThisDevice_andNeedsAFirstUnlock() =
        runTest {
            createStore().save("abc123-first-key")

            assertEquals(
                bridged(kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly),
                savedAttributes()[bridged(kSecAttrAccessible)],
            )
        }

    private fun savedAttributes(): Map<Any?, *> =
        memScoped {
            val query = CFDictionaryCreateMutable(null, 0, null, null)
            val service = CFBridgingRetain(KeychainApiKeyStore.SERVICE)
            val account = CFBridgingRetain(KeychainApiKeyStore.ACCOUNT)
            try {
                CFDictionaryAddValue(query, kSecClass, kSecClassGenericPassword)
                CFDictionaryAddValue(query, kSecAttrService, service)
                CFDictionaryAddValue(query, kSecAttrAccount, account)
                CFDictionaryAddValue(query, kSecReturnAttributes, kCFBooleanTrue)
                val result = alloc<CFTypeRefVar>()
                assertEquals(errSecSuccess, SecItemCopyMatching(query, result.ptr))
                CFBridgingRelease(result.value) as Map<Any?, *>
            } finally {
                service?.let(::CFRelease)
                account?.let(::CFRelease)
                query?.let(::CFRelease)
            }
        }

    private fun bridged(constant: CFStringRef?): Any? = CFBridgingRelease(CFRetain(constant))
}

@file:OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)

package com.gokova.deutschquest.core.security

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import platform.CoreFoundation.CFDictionaryAddValue
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFDictionaryRef
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFStringRef
import platform.CoreFoundation.CFTypeRef
import platform.CoreFoundation.CFTypeRefVar
import platform.CoreFoundation.kCFBooleanTrue
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.NSString
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Security.SecItemAdd
import platform.Security.SecItemCopyMatching
import platform.Security.SecItemDelete
import platform.Security.SecItemUpdate
import platform.Security.errSecItemNotFound
import platform.Security.errSecSuccess
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrAccount
import platform.Security.kSecAttrService
import platform.Security.kSecClass
import platform.Security.kSecClassGenericPassword
import platform.Security.kSecMatchLimit
import platform.Security.kSecMatchLimitOne
import platform.Security.kSecReturnData
import platform.Security.kSecValueData

/**
 * Keeps the key as a generic-password Keychain item that never leaves this device and becomes
 * readable after the first unlock.
 */
internal class KeychainApiKeyStore : ApiKeyStore {
    private val lock = Mutex()

    override suspend fun load(): String? = locked { read() }

    override suspend fun save(key: String) = locked { write(key) }

    override suspend fun clear() = locked { delete() }

    private suspend fun <T> locked(block: () -> T): T =
        withContext(Dispatchers.Default) {
            lock.withLock {
                forgetKeyOfAnEarlierInstall()
                block()
            }
        }

    // A Keychain item outlives the app, the user defaults do not: no marker means a new install.
    private fun forgetKeyOfAnEarlierInstall() {
        val defaults = NSUserDefaults.standardUserDefaults
        if (defaults.boolForKey(INSTALL_MARKER)) return
        delete()
        defaults.setBool(true, forKey = INSTALL_MARKER)
    }

    private fun delete() {
        val status = withQuery { SecItemDelete(it) }
        check(status == errSecSuccess || status == errSecItemNotFound) {
            "Keychain delete failed with status $status"
        }
    }

    private fun read(): String? =
        memScoped {
            val result = alloc<CFTypeRefVar>()
            val status =
                withQuery(kSecReturnData to kCFBooleanTrue, kSecMatchLimit to kSecMatchLimitOne) {
                    SecItemCopyMatching(it, result.ptr)
                }
            when (status) {
                errSecSuccess ->
                    (CFBridgingRelease(result.value) as? NSData)?.let {
                        NSString.create(data = it, encoding = NSUTF8StringEncoding)?.toString()
                    }
                errSecItemNotFound -> null
                else -> error("Keychain read failed with status $status")
            }
        }

    private fun write(key: String) {
        val bytes = key.encodeToByteArray()
        val data =
            if (bytes.isEmpty()) {
                NSData()
            } else {
                bytes.usePinned { pinned ->
                    NSData.create(bytes = pinned.addressOf(0), length = bytes.size.convert())
                }
            }
        val retainedData = CFBridgingRetain(data)
        try {
            var status = update(retainedData)
            if (status == errSecItemNotFound) {
                status =
                    withQuery(
                        kSecValueData to retainedData,
                        kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly,
                    ) { SecItemAdd(it, null) }
            }
            check(status == errSecSuccess) { "Keychain write failed with status $status" }
        } finally {
            retainedData?.let(::CFRelease)
        }
    }

    private fun update(data: CFTypeRef?): Int {
        val changes = CFDictionaryCreateMutable(null, 0, null, null)
        try {
            CFDictionaryAddValue(changes, kSecValueData, data)
            CFDictionaryAddValue(
                changes,
                kSecAttrAccessible,
                kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly,
            )
            return withQuery { SecItemUpdate(it, changes) }
        } finally {
            changes?.let(::CFRelease)
        }
    }

    private fun <T> withQuery(
        vararg extras: Pair<CFStringRef?, CFTypeRef?>,
        block: (CFDictionaryRef?) -> T,
    ): T {
        val query = CFDictionaryCreateMutable(null, 0, null, null)
        val service = CFBridgingRetain(SERVICE)
        val account = CFBridgingRetain(ACCOUNT)
        try {
            CFDictionaryAddValue(query, kSecClass, kSecClassGenericPassword)
            CFDictionaryAddValue(query, kSecAttrService, service)
            CFDictionaryAddValue(query, kSecAttrAccount, account)
            extras.forEach { (name, value) -> CFDictionaryAddValue(query, name, value) }
            return block(query)
        } finally {
            service?.let(::CFRelease)
            account?.let(::CFRelease)
            query?.let(::CFRelease)
        }
    }

    internal companion object {
        const val INSTALL_MARKER = "com.gokova.deutschquest.api-key-install"
        const val SERVICE = "com.gokova.deutschquest.api-key"
        const val ACCOUNT = "gemini"
    }
}

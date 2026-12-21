package com.gokova.deutschquest.core.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.ProviderException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypts the key with a non-exportable Android Keystore AES-GCM key and keeps only the
 * ciphertext (random IV followed by the encrypted bytes) in [file].
 */
internal class AndroidKeystoreApiKeyStore(
    private val file: File,
) : ApiKeyStore {
    private val writeLock = Mutex()

    override suspend fun load(): String? =
        withContext(Dispatchers.IO) {
            try {
                writeLock.withLock { if (file.exists()) decrypt(file.readBytes()) else null }
            } catch (_: IOException) {
                null
            } catch (_: GeneralSecurityException) {
                null
            } catch (_: ProviderException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            }
        }

    override suspend fun save(key: String) {
        withContext(Dispatchers.IO) { writeLock.withLock { write(key) } }
    }

    override suspend fun clear() {
        withContext(Dispatchers.IO) {
            writeLock.withLock {
                check(!file.exists() || file.delete()) { "Could not remove the encrypted key" }
            }
        }
    }

    private fun write(key: String) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val sealed = cipher.iv + cipher.doFinal(key.toByteArray(Charsets.UTF_8))
        file.parentFile?.mkdirs()
        val pending = File(file.parentFile, "${file.name}.tmp")
        try {
            pending.writeBytes(sealed)
            // On Android renameTo replaces the old file in one step, so a failure keeps the old
            // key. Only a desktop JVM (host tests) refuses to replace, hence the fallback.
            val stored = pending.renameTo(file) || (file.delete() && pending.renameTo(file))
            check(stored) { "Could not store the encrypted key" }
        } finally {
            pending.delete()
        }
    }

    private fun decrypt(sealed: ByteArray): String? {
        require(sealed.size > IV_SIZE_BYTES) { "Stored key is too short" }
        // Reading never creates a Keystore key; a missing key means the file is unreadable.
        val secretKey = existingSecretKey() ?: return null
        val cipher = Cipher.getInstance(TRANSFORMATION)
        val spec = GCMParameterSpec(TAG_SIZE_BITS, sealed, 0, IV_SIZE_BYTES)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
        val plain = cipher.doFinal(sealed, IV_SIZE_BYTES, sealed.size - IV_SIZE_BYTES)
        return String(plain, Charsets.UTF_8)
    }

    private fun secretKey(): SecretKey = existingSecretKey() ?: createSecretKey()

    private fun existingSecretKey(): SecretKey? {
        val keyStore = KeyStore.getInstance(PROVIDER).apply { load(null) }
        return keyStore.getKey(KEY_ALIAS, null) as? SecretKey
    }

    private fun createSecretKey(): SecretKey {
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER)
        val purposes = KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        val spec =
            KeyGenParameterSpec
                .Builder(KEY_ALIAS, purposes)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(KEY_SIZE_BITS)
                .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private companion object {
        const val PROVIDER = "AndroidKeyStore"
        const val KEY_ALIAS = "deutschquest_api_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val KEY_SIZE_BITS = 256
        const val IV_SIZE_BYTES = 12
        const val TAG_SIZE_BITS = 128
    }
}

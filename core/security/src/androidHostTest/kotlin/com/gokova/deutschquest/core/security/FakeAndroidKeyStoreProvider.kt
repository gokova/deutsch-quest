package com.gokova.deutschquest.core.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.InputStream
import java.io.OutputStream
import java.security.Key
import java.security.KeyStoreSpi
import java.security.Provider
import java.security.SecureRandom
import java.security.Security
import java.security.cert.Certificate
import java.security.spec.AlgorithmParameterSpec
import java.util.Collections
import java.util.Date
import java.util.Enumeration
import javax.crypto.KeyGenerator
import javax.crypto.KeyGeneratorSpi
import javax.crypto.SecretKey

/**
 * Robolectric has no "AndroidKeyStore" provider. This fake keeps AES keys in memory, so the
 * host test can run the production encrypt and decrypt code. It does not model the hardware or
 * non-exportable guarantees; those are checked by review and on a phone.
 */
object FakeAndroidKeyStoreProvider {
    private const val NAME = "AndroidKeyStore"
    private val keys = mutableMapOf<String, SecretKey>()

    fun install() {
        Security.removeProvider(NAME)
        keys.clear()
        Security.addProvider(FakeProvider())
    }

    fun uninstall() {
        Security.removeProvider(NAME)
        keys.clear()
    }

    private class FakeProvider : Provider(NAME, 1.0, "In-memory AndroidKeyStore for host tests") {
        init {
            put("KeyStore.$NAME", FakeKeyStoreSpi::class.java.name)
            put("KeyGenerator.AES", FakeKeyGeneratorSpi::class.java.name)
        }
    }

    class FakeKeyStoreSpi : KeyStoreSpi() {
        override fun engineGetKey(
            alias: String,
            password: CharArray?,
        ): Key? = keys[alias]

        override fun engineContainsAlias(alias: String): Boolean = alias in keys

        override fun engineIsKeyEntry(alias: String): Boolean = alias in keys

        override fun engineSize(): Int = keys.size

        override fun engineAliases(): Enumeration<String> =
            Collections.enumeration(keys.keys.toList())

        override fun engineLoad(
            stream: InputStream?,
            password: CharArray?,
        ) = Unit

        override fun engineStore(
            stream: OutputStream?,
            password: CharArray?,
        ) = Unit

        override fun engineDeleteEntry(alias: String) {
            keys.remove(alias)
        }

        override fun engineGetCertificateChain(alias: String): Array<Certificate>? = null

        override fun engineGetCertificate(alias: String): Certificate? = null

        override fun engineGetCreationDate(alias: String): Date? = null

        override fun engineSetKeyEntry(
            alias: String,
            key: Key,
            password: CharArray?,
            chain: Array<Certificate>?,
        ) = throw UnsupportedOperationException()

        override fun engineSetKeyEntry(
            alias: String,
            key: ByteArray?,
            chain: Array<Certificate>?,
        ) = throw UnsupportedOperationException()

        override fun engineSetCertificateEntry(
            alias: String,
            cert: Certificate?,
        ) = throw UnsupportedOperationException()

        override fun engineIsCertificateEntry(alias: String): Boolean = false

        override fun engineGetCertificateAlias(cert: Certificate?): String? = null
    }

    class FakeKeyGeneratorSpi : KeyGeneratorSpi() {
        private var alias: String? = null
        private var sizeBits = 0

        override fun engineInit(random: SecureRandom?) = throw UnsupportedOperationException()

        override fun engineInit(
            keysize: Int,
            random: SecureRandom?,
        ) = throw UnsupportedOperationException()

        override fun engineInit(
            params: AlgorithmParameterSpec,
            random: SecureRandom?,
        ) {
            val spec = params as KeyGenParameterSpec
            val purposes = KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            check(spec.purposes == purposes) { "Key must serve encrypt and decrypt only" }
            check(
                spec.blockModes.toList() == listOf(KeyProperties.BLOCK_MODE_GCM),
            ) { "Key must use GCM" }
            check(
                spec.encryptionPaddings.toList() == listOf(KeyProperties.ENCRYPTION_PADDING_NONE),
            ) {
                "GCM takes no padding"
            }
            check(spec.keySize == 256) { "Key must be 256 bits" }
            alias = spec.keystoreAlias
            sizeBits = spec.keySize
        }

        override fun engineGenerateKey(): SecretKey {
            val generator = KeyGenerator.getInstance("AES", "SunJCE")
            generator.init(sizeBits)
            return generator.generateKey().also { keys[checkNotNull(alias)] = it }
        }
    }
}

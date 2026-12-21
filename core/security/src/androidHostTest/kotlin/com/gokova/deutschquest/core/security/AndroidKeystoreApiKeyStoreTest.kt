package com.gokova.deutschquest.core.security

import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
class AndroidKeystoreApiKeyStoreTest : ApiKeyStoreContract() {
    @get:Rule
    val folder = TemporaryFolder()

    private val file: File by lazy { File(folder.root, "api_key.bin") }

    @BeforeTest
    fun installFakeKeyStore() = FakeAndroidKeyStoreProvider.install()

    @AfterTest
    fun removeFakeKeyStore() = FakeAndroidKeyStoreProvider.uninstall()

    override fun createStore(): ApiKeyStore = AndroidKeystoreApiKeyStore(file)

    @Test
    fun save_writesOnlyCiphertextToDisk() =
        runTest {
            val plainKey = "abc123-secret-gemini-key"

            createStore().save(plainKey)

            val stored = file.readBytes()
            assertNotEquals(plainKey, String(stored, Charsets.UTF_8))
            assertFalse(String(stored, Charsets.ISO_8859_1).contains(plainKey))
            assertFalse(String(stored, Charsets.ISO_8859_1).contains("secret"))
        }

    @Test
    fun load_withCorruptedCiphertext_returnsNull() =
        runTest {
            val store = createStore()
            store.save("abc123-secret-gemini-key")
            val stored = file.readBytes()
            stored[stored.lastIndex] = (stored.last().toInt() xor 1).toByte()
            file.writeBytes(stored)

            assertNull(store.load())
        }

    @Test
    fun load_withTruncatedFile_returnsNull() =
        runTest {
            file.writeBytes(byteArrayOf(1, 2, 3))

            assertNull(createStore().load())
        }

    @Test
    fun save_leavesNoTemporaryFileBehind() =
        runTest {
            val store = createStore()
            store.save("abc123-secret-gemini-key")
            store.save("xyz789-secret-gemini-key")

            assertEquals(listOf("api_key.bin"), folder.root.list()?.toList())
        }

    @Test
    fun clear_deletesTheStoredFile() =
        runTest {
            val store = createStore()
            store.save("abc123-secret-gemini-key")

            store.clear()

            assertFalse(file.exists())
        }

    @Test
    fun load_whenKeystoreAliasMissing_returnsNull() =
        runTest {
            val store = createStore()
            store.save("abc123-secret-gemini-key")
            FakeAndroidKeyStoreProvider.uninstall()
            FakeAndroidKeyStoreProvider.install()

            assertNull(store.load())
        }

    @Test
    fun save_createsMissingParentDirectory() =
        runTest {
            val nested = File(folder.root, "nested/dir/api_key.bin")
            val store = AndroidKeystoreApiKeyStore(nested)

            store.save("abc123-secret-gemini-key")

            assertEquals("abc123-secret-gemini-key", store.load())
        }
}

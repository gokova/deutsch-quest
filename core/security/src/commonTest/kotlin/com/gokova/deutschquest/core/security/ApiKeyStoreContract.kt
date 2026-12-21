package com.gokova.deutschquest.core.security

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Behaviour every platform [ApiKeyStore] must keep; each platform test supplies its store. */
abstract class ApiKeyStoreContract {
    protected abstract fun createStore(): ApiKeyStore

    @Test
    fun load_withNothingStored_returnsNull() =
        runTest {
            assertNull(createStore().load())
        }

    @Test
    fun save_thenLoad_returnsTheSavedKey() =
        runTest {
            val store = createStore()

            store.save("abc123-first-key")

            assertEquals("abc123-first-key", store.load())
        }

    @Test
    fun save_twice_replacesTheEarlierKey() =
        runTest {
            val store = createStore()
            store.save("abc123-first-key")

            store.save("xyz789-second-key")

            assertEquals("xyz789-second-key", store.load())
        }

    @Test
    fun save_thenLoadFromNewStore_returnsTheSavedKey() =
        runTest {
            createStore().save("abc123-first-key")

            assertEquals("abc123-first-key", createStore().load())
        }

    @Test
    fun clear_removesTheStoredKey() =
        runTest {
            val store = createStore()
            store.save("abc123-first-key")

            store.clear()

            assertNull(store.load())
        }

    @Test
    fun clear_withNothingStored_doesNothing() =
        runTest {
            val store = createStore()

            store.clear()

            assertNull(store.load())
        }

    @Test
    fun save_afterClear_storesTheNewKey() =
        runTest {
            val store = createStore()
            store.save("abc123-first-key")
            store.clear()

            store.save("xyz789-second-key")

            assertEquals("xyz789-second-key", store.load())
        }

    @Test
    fun save_emptyAndMultiByteUtf8_roundTripsAndReplacesWithShorter() =
        runTest {
            val store = createStore()
            store.save("long-key-äöüß-€")
            assertEquals("long-key-äöüß-€", store.load())

            store.save("short")
            assertEquals("short", store.load())

            store.save("")
            assertEquals("", store.load())
        }
}

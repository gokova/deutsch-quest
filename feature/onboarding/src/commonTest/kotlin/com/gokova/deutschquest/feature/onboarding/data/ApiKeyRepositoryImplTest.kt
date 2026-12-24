package com.gokova.deutschquest.feature.onboarding.data

import com.gokova.deutschquest.core.security.ApiKeyStore
import com.gokova.deutschquest.feature.onboarding.data.repository.ApiKeyRepositoryImpl
import com.gokova.deutschquest.feature.onboarding.fake.FakeApiKeyStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ApiKeyRepositoryImplTest {
    @Test
    fun observeMasked_withNothingStored_emitsNull() =
        runTest {
            assertNull(ApiKeyRepositoryImpl(FakeApiKeyStore()).observeMasked().first())
        }

    @Test
    fun observeMasked_withBlankStoredValue_emitsNull() =
        runTest {
            assertNull(
                ApiKeyRepositoryImpl(FakeApiKeyStore(stored = "   ")).observeMasked().first(),
            )
        }

    @Test
    fun observeMasked_withAnUnreadableStore_emitsNull() =
        runTest {
            val repository = ApiKeyRepositoryImpl(FakeApiKeyStore(failOnLoad = true))

            assertNull(repository.observeMasked().first())
        }

    @Test
    fun save_propagatesStoreFailure() =
        runTest {
            val repository = ApiKeyRepositoryImpl(FakeApiKeyStore(failOnSave = true))

            assertFailsWith<IllegalStateException> { repository.save("abc123-first-key-1111") }
        }

    @Test
    fun save_storesTheKeyAndMasksItWhenObserved() =
        runTest {
            val store = FakeApiKeyStore()
            val repository = ApiKeyRepositoryImpl(store)

            repository.save("abc123-first-key-1111")

            assertEquals("abc123-first-key-1111", store.stored)
            assertEquals("••••••••1111", repository.observeMasked().first()?.display)
        }

    @Test
    fun remove_clearsTheStore_andObserveMaskedEmitsNull() =
        runTest {
            val store = FakeApiKeyStore(stored = "abc123-first-key-1111")
            val repository = ApiKeyRepositoryImpl(store)

            repository.remove()

            assertNull(store.stored)
            assertNull(repository.observeMasked().first())
        }

    @Test
    fun remove_whenTheStoreFailsToClear_propagatesFailureAndLeavesTheKeyAsItWas() =
        runTest {
            val store = FakeApiKeyStore(stored = "abc123-first-key-1111", failOnClear = true)
            val repository = ApiKeyRepositoryImpl(store)

            assertFailsWith<IllegalStateException> { repository.remove() }
            assertEquals("abc123-first-key-1111", store.stored)
            assertEquals("••••••••1111", repository.observeMasked().first()?.display)
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun save_twice_emitsTheReplacedKeyToAnActiveObserver() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = ApiKeyRepositoryImpl(FakeApiKeyStore())
            val seen = mutableListOf<String?>()
            val job =
                launch {
                    repository.observeMasked().take(3).toList().forEach {
                        seen +=
                            it?.display
                    }
                }

            repository.save("abc123-first-key-1111")
            repository.save("xyz789-second-key-2222")
            job.join()

            assertEquals(listOf(null, "••••••••1111", "••••••••2222"), seen)
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun remove_emitsNullToAnActiveObserver() =
        runTest(UnconfinedTestDispatcher()) {
            val repository =
                ApiKeyRepositoryImpl(FakeApiKeyStore(stored = "abc123-first-key-1111"))
            val seen = mutableListOf<String?>()
            val job =
                launch {
                    repository.observeMasked().take(2).toList().forEach { seen += it?.display }
                }

            repository.remove()
            job.join()

            assertEquals(listOf("••••••••1111", null), seen)
        }

    @Test
    fun remove_propagatesCancellationException() =
        runTest {
            val cancellingStore =
                object : ApiKeyStore {
                    override suspend fun load(): String = "abc123-first-key-1111"

                    override suspend fun save(key: String) = Unit

                    override suspend fun clear() {
                        throw CancellationException("cancelled")
                    }
                }
            val repository = ApiKeyRepositoryImpl(cancellingStore)

            assertFailsWith<CancellationException> { repository.remove() }
        }
}

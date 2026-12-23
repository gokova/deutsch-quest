package com.gokova.deutschquest.feature.onboarding.data

import com.gokova.deutschquest.feature.onboarding.data.repository.ApiKeyRepositoryImpl
import com.gokova.deutschquest.feature.onboarding.fake.FakeApiKeyStore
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
}

package com.gokova.deutschquest.feature.onboarding.domain

import com.gokova.deutschquest.feature.onboarding.domain.usecase.ObserveMaskedApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.RemoveApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.domain.usecase.SaveApiKeyUseCase
import com.gokova.deutschquest.feature.onboarding.fake.FakeApiKeyRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ApiKeyUseCasesTest {
    @Test
    fun save_trimsTheKeyBeforeStoringIt() =
        runTest {
            val repository = FakeApiKeyRepository()

            SaveApiKeyUseCase(repository)("  abc123-new-key-value \n")

            assertEquals(listOf("abc123-new-key-value"), repository.savedKeys)
        }

    @Test
    fun save_ignoresABlankKey() =
        runTest {
            val repository = FakeApiKeyRepository(storedKey = "abc123-existing-key")

            SaveApiKeyUseCase(repository)("   ")

            assertEquals(emptyList(), repository.savedKeys)
        }

    @Test
    fun observeMasked_withNoKey_emitsNull() =
        runTest {
            assertNull(ObserveMaskedApiKeyUseCase(FakeApiKeyRepository())().first())
        }

    @Test
    fun observeMasked_withKey_emitsMaskedKeyNeverThePlainOne() =
        runTest {
            val masked =
                ObserveMaskedApiKeyUseCase(
                    FakeApiKeyRepository("abc123-existing-key"),
                )().first()

            assertEquals("••••••••-key", masked?.display)
        }

    @Test
    fun remove_clearsTheStoredKey() =
        runTest {
            val repository = FakeApiKeyRepository(storedKey = "abc123-existing-key")

            RemoveApiKeyUseCase(repository)()

            assertNull(repository.observeMasked().first())
        }
}

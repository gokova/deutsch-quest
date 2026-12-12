package com.gokova.deutschquest.feature.template.domain.usecase

import com.gokova.deutschquest.feature.template.fake.FakeTemplateCounterRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CounterUseCasesTest {
    private lateinit var repository: FakeTemplateCounterRepository
    private lateinit var getCounterUseCase: GetCounterUseCase
    private lateinit var incrementCounterUseCase: IncrementCounterUseCase
    private lateinit var decrementCounterUseCase: DecrementCounterUseCase
    private lateinit var resetCounterUseCase: ResetCounterUseCase

    @BeforeTest
    fun setUp() {
        repository = FakeTemplateCounterRepository(initialCount = 0)
        getCounterUseCase = GetCounterUseCase(repository)
        incrementCounterUseCase = IncrementCounterUseCase(repository)
        decrementCounterUseCase = DecrementCounterUseCase(repository)
        resetCounterUseCase = ResetCounterUseCase(repository)
    }

    @Test
    fun incrementCounterUseCase_incrementsValue() =
        runTest {
            incrementCounterUseCase()
            val result = getCounterUseCase().first()
            assertEquals(1, result.value)
        }

    @Test
    fun decrementCounterUseCase_decrementsValue() =
        runTest {
            incrementCounterUseCase()
            incrementCounterUseCase()
            decrementCounterUseCase()
            val result = getCounterUseCase().first()
            assertEquals(1, result.value)
        }

    @Test
    fun resetCounterUseCase_resetsValueToZero() =
        runTest {
            incrementCounterUseCase()
            incrementCounterUseCase()
            resetCounterUseCase()
            val result = getCounterUseCase().first()
            assertEquals(0, result.value)
        }
}

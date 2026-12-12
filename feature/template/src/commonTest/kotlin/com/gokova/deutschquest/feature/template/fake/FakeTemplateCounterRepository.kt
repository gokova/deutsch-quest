package com.gokova.deutschquest.feature.template.fake

import com.gokova.deutschquest.feature.template.domain.model.Counter
import com.gokova.deutschquest.feature.template.domain.repository.TemplateCounterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FakeTemplateCounterRepository(
    initialCount: Int = 0,
) : TemplateCounterRepository {
    private val state = MutableStateFlow(Counter(value = initialCount))

    override fun observeCounter(): Flow<Counter> = state.asStateFlow()

    override suspend fun increment() {
        state.update { it.copy(value = it.value + 1) }
    }

    override suspend fun decrement() {
        state.update { it.copy(value = (it.value - 1).coerceAtLeast(0)) }
    }

    override suspend fun reset() {
        state.value = Counter(value = 0)
    }
}

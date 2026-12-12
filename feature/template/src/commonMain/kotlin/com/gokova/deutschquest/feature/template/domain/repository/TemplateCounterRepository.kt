package com.gokova.deutschquest.feature.template.domain.repository

import com.gokova.deutschquest.feature.template.domain.model.Counter
import kotlinx.coroutines.flow.Flow

interface TemplateCounterRepository {
    fun observeCounter(): Flow<Counter>

    suspend fun increment()

    suspend fun decrement()

    suspend fun reset()
}

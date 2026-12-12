package com.gokova.deutschquest.feature.template.data.repository

import com.gokova.deutschquest.feature.template.data.datasource.TemplateCounterDataSource
import com.gokova.deutschquest.feature.template.domain.model.Counter
import com.gokova.deutschquest.feature.template.domain.repository.TemplateCounterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TemplateCounterRepositoryImpl(
    private val dataSource: TemplateCounterDataSource,
) : TemplateCounterRepository {
    override fun observeCounter(): Flow<Counter> =
        dataSource.observeCount().map { count ->
            Counter(
                value = count,
            )
        }

    override suspend fun increment() {
        dataSource.increment()
    }

    override suspend fun decrement() {
        dataSource.decrement()
    }

    override suspend fun reset() {
        dataSource.reset()
    }
}

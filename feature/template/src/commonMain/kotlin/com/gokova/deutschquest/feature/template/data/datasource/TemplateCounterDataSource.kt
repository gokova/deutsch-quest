package com.gokova.deutschquest.feature.template.data.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * In-memory reactive data source demonstrating reactive stream contracts.
 * Can be replaced by Room DAO or DataStore preferences without altering domain contracts.
 */
class TemplateCounterDataSource {
    private val counterFlow = MutableStateFlow(0)

    fun observeCount(): Flow<Int> = counterFlow.asStateFlow()

    fun increment() {
        counterFlow.update { it + 1 }
    }

    fun decrement() {
        counterFlow.update { (it - 1).coerceAtLeast(0) }
    }

    fun reset() {
        counterFlow.value = 0
    }
}

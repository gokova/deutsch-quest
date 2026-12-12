package com.gokova.deutschquest.feature.template.domain.usecase

import com.gokova.deutschquest.feature.template.domain.model.Counter
import com.gokova.deutschquest.feature.template.domain.repository.TemplateCounterRepository
import kotlinx.coroutines.flow.Flow

class GetCounterUseCase(
    private val repository: TemplateCounterRepository,
) {
    operator fun invoke(): Flow<Counter> = repository.observeCounter()
}

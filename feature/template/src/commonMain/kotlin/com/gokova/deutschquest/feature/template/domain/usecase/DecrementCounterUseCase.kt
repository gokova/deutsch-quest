package com.gokova.deutschquest.feature.template.domain.usecase

import com.gokova.deutschquest.feature.template.domain.repository.TemplateCounterRepository

class DecrementCounterUseCase(
    private val repository: TemplateCounterRepository,
) {
    suspend operator fun invoke() {
        repository.decrement()
    }
}

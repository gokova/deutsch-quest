package com.gokova.deutschquest.feature.template.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokova.deutschquest.feature.template.domain.usecase.DecrementCounterUseCase
import com.gokova.deutschquest.feature.template.domain.usecase.GetCounterUseCase
import com.gokova.deutschquest.feature.template.domain.usecase.IncrementCounterUseCase
import com.gokova.deutschquest.feature.template.domain.usecase.ResetCounterUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TemplateCounterViewModel(
    getCounterUseCase: GetCounterUseCase,
    private val incrementCounterUseCase: IncrementCounterUseCase,
    private val decrementCounterUseCase: DecrementCounterUseCase,
    private val resetCounterUseCase: ResetCounterUseCase,
) : ViewModel() {
    private val _events = Channel<TemplateCounterUiEvent>(Channel.BUFFERED)
    val events: Flow<TemplateCounterUiEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<TemplateCounterUiState> =
        getCounterUseCase()
            .map { counter ->
                TemplateCounterUiState.Content(count = counter.value)
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = TemplateCounterUiState.Loading,
            )

    fun onIncrement() {
        viewModelScope.launch {
            incrementCounterUseCase()
        }
    }

    fun onDecrement() {
        viewModelScope.launch {
            decrementCounterUseCase()
        }
    }

    fun onReset() {
        viewModelScope.launch {
            resetCounterUseCase()
            _events.send(TemplateCounterUiEvent.ShowSnackbar("Counter reset"))
        }
    }
}

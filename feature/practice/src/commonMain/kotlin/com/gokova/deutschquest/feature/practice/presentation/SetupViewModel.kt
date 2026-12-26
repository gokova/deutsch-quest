package com.gokova.deutschquest.feature.practice.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.feature.practice.domain.model.DEFAULT_SESSION_OPTIONS
import com.gokova.deutschquest.feature.practice.domain.model.SetupData
import com.gokova.deutschquest.feature.practice.domain.usecase.LoadSetupUseCase
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The Lückentext setup sheet's choices, from opening until Start or dismiss. */
class SetupViewModel(
    private val loadSetup: LoadSetupUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<SetupUiState>(SetupUiState.Loading)
    val uiState: StateFlow<SetupUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    /** Loads once per opening; a rotation calls this again and keeps the choices. */
    fun load() {
        if (loadJob != null) return
        loadJob =
            viewModelScope.launch {
                val data =
                    try {
                        loadSetup(ExerciseType.LUECKENTEXT)
                    } catch (cancellation: CancellationException) {
                        throw cancellation
                    } catch (_: Exception) {
                        SetupData(DEFAULT_SESSION_OPTIONS, emptyList(), emptyList())
                    }
                _uiState.value = data.toSetupContent()
            }
    }

    fun reset() {
        loadJob?.cancel()
        loadJob = null
        _uiState.value = SetupUiState.Loading
    }

    /** Applies one of the choices in SetupEdits.kt to the open sheet. */
    fun onEdit(edit: SetupUiState.Content.() -> SetupUiState.Content) =
        _uiState.update { if (it is SetupUiState.Content) it.edit() else it }
}

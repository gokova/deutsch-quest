package com.gokova.deutschquest.feature.practice.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.feature.practice.domain.model.DEFAULT_SESSION_OPTIONS
import com.gokova.deutschquest.feature.practice.domain.model.TurnOutcome
import com.gokova.deutschquest.feature.practice.domain.usecase.GetSessionSnapshotUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.LeaveSessionUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.RefreshSuggestionsUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.PlayTurnUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.StartSessionUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** One [SessionUiState] per AD-27; `PlayTurnUseCase` is the only tutor call this ever makes. */
class SessionViewModel(
    private val startSession: StartSessionUseCase,
    private val playTurn: PlayTurnUseCase,
    private val getSessionSnapshot: GetSessionSnapshotUseCase,
    private val leaveSession: LeaveSessionUseCase,
    private val refreshSuggestions: RefreshSuggestionsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<SessionUiState>(SessionUiState.Opening)
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    private val _events = Channel<SessionUiEvent>(Channel.BUFFERED)
    val events: Flow<SessionUiEvent> = _events.receiveAsFlow()

    private var sessionId: Long? = null
    private var cleared = false
    private var options: SessionOptions = DEFAULT_SESSION_OPTIONS
    private var turnJob: Job? = null
    private var preSendContent: SessionUiState.Content? = null

    /** Opens the session once: the screen calls this again after a rotation, which does nothing. */
    fun start(options: SessionOptions) {
        if (turnJob != null) return
        this.options = options
        launchTurn { openSession() }
    }

    fun onRetryOpen() {
        if (_uiState.value != SessionUiState.OpenFailed) return
        _uiState.value = SessionUiState.Opening
        launchTurn {
            val existing = sessionId?.let { getSessionSnapshot(it) }
            if (existing != null && existing.items.isNotEmpty()) {
                _uiState.value = existing.toContent()
            } else {
                openSession()
            }
        }
    }

    fun onSend(answer: String) {
        val id = sessionId
        val current = _uiState.value as? SessionUiState.Content
        val canSend = current != null && !current.isSending && !current.isFinished
        if (id != null && canSend && answer.isNotBlank()) {
            preSendContent = current
            _uiState.value = current.withPendingAnswer(answer)
            launchTurn { applyOutcome(id, playTurn(id, answer)) }
        }
    }

    /** Back, or Repeat replacing this screen: the unfinished session is kept as Left. */
    public override fun onCleared() {
        cleared = true
        sessionId?.let { leaveSession(it) }
    }

    private suspend fun openSession() {
        val id = sessionId ?: createSession()
        applyOutcome(id, playTurn(id, answer = null))
    }

    private suspend fun createSession(): Long {
        val callerContext = currentCoroutineContext()
        if (cleared || !callerContext.isActive) throw CancellationException("Session left")
        val created =
            withContext(NonCancellable) {
                startSession(ExerciseType.LUECKENTEXT, options, OPEN_KIND_COLD)
            }
        if (cleared || !callerContext.isActive) {
            leaveSession(created.id)
            throw CancellationException("Session left")
        }
        sessionId = created.id
        if (created.leftAnother) _events.send(SessionUiEvent.ShowSavedToRecent)
        return created.id
    }

    /** A thrown database or key-store error ends as the same generic failure, never a crash. */
    private fun launchTurn(turn: suspend () -> Unit) {
        turnJob =
            viewModelScope.launch {
                try {
                    turn()
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    onFailure()
                }
            }
    }

    private suspend fun applyOutcome(
        sessionId: Long,
        outcome: TurnOutcome,
    ) {
        when (outcome) {
            TurnOutcome.Applied -> {
                val snapshot = getSessionSnapshot(sessionId) ?: return onFailure()
                preSendContent = null
                _uiState.value = snapshot.toContent()
                if (snapshot.isFinished) refreshSuggestions(sessionId)
            }
            is TurnOutcome.Failed -> onFailure()
        }
    }

    /** AD-27: stop the indicator, enable Send, one generic snackbar; Opening becomes OpenFailed. */
    private suspend fun onFailure() {
        val current = _uiState.value
        if (current is SessionUiState.Content) {
            // Show what is really stored: the answer survives a failed tutor call.
            val fallback = (preSendContent ?: current).copy(isSending = false)
            _uiState.value = storedContent() ?: fallback
            preSendContent = null
            _events.send(SessionUiEvent.ShowGenericFailure)
        } else {
            _uiState.value = SessionUiState.OpenFailed
        }
    }

    private suspend fun storedContent(): SessionUiState.Content? =
        try {
            sessionId?.let { getSessionSnapshot(it) }?.toContent()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            null
        }

    private companion object {
        const val OPEN_KIND_COLD = "COLD"
    }
}

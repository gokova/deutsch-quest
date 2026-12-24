package com.gokova.deutschquest.feature.practice.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.feature.practice.domain.model.DEFAULT_SESSION_OPTIONS
import com.gokova.deutschquest.feature.practice.domain.model.TurnOutcome
import com.gokova.deutschquest.feature.practice.domain.usecase.GetSessionSnapshotUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.PlayTurnUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.StartSessionUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** One [SessionUiState] per AD-27; `PlayTurnUseCase` is the only tutor call this ever makes. */
class SessionViewModel(
    private val startSession: StartSessionUseCase,
    private val playTurn: PlayTurnUseCase,
    private val getSessionSnapshot: GetSessionSnapshotUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<SessionUiState>(SessionUiState.Opening)
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    private val _events = Channel<SessionUiEvent>(Channel.BUFFERED)
    val events: Flow<SessionUiEvent> = _events.receiveAsFlow()

    private var sessionId: Long? = null
    private var turnJob: Job? = null
    private var preSendContent: SessionUiState.Content? = null

    /** Opens the session once: the screen calls this again after a rotation, which does nothing. */
    fun start() {
        if (turnJob == null) open()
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

    private fun open() = launchTurn { openSession() }

    private suspend fun openSession() {
        val id =
            sessionId ?: startSession(
                exerciseType = ExerciseType.LUECKENTEXT,
                options = DEFAULT_SESSION_OPTIONS,
                tutorLanguage = TutorLanguage.ENGLISH,
                openKind = OPEN_KIND_COLD,
            )
        sessionId = id
        applyOutcome(id, playTurn(id, answer = null))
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

    /** The sent answer shows at once; a repeat of an unanswered one is not shown twice. */
    private fun SessionUiState.Content.withPendingAnswer(answer: String): SessionUiState.Content {
        val pending = ChatMessageUi(fromUser = true, text = answer)
        val shown = if (messages.lastOrNull() == pending) messages else messages + pending
        return copy(messages = shown, isSending = true)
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

package com.gokova.deutschquest.feature.practice.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.feature.practice.domain.model.DEFAULT_SESSION_OPTIONS
import com.gokova.deutschquest.feature.practice.domain.model.SessionStatus
import com.gokova.deutschquest.feature.practice.domain.model.TurnFailure
import com.gokova.deutschquest.feature.practice.domain.model.TurnOutcome
import com.gokova.deutschquest.feature.practice.domain.usecase.GetSessionSnapshotUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.LeaveSessionUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.RefreshSuggestionsUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.PlayTurnUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.StartSessionUseCase
import com.gokova.deutschquest.feature.practice.domain.usecase.orNull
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

/**
 * One [SessionUiState]; `PlayTurnUseCase` is the only tutor call this ever makes. The session id
 * is saved, so a system kill restores the same session instead of opening a new one.
 */
class SessionViewModel(
    private val startSession: StartSessionUseCase,
    private val playTurn: PlayTurnUseCase,
    private val getSessionSnapshot: GetSessionSnapshotUseCase,
    private val leaveSession: LeaveSessionUseCase,
    private val refreshSuggestions: RefreshSuggestionsUseCase,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow<SessionUiState>(SessionUiState.Opening)
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    private val _events = Channel<SessionUiEvent>(Channel.BUFFERED)
    val events: Flow<SessionUiEvent> = _events.receiveAsFlow()

    private var sessionId: Long?
        get() = savedState[SESSION_ID_KEY]
        set(value) {
            savedState[SESSION_ID_KEY] = value
        }
    private var cleared = false
    private var options: SessionOptions = DEFAULT_SESSION_OPTIONS
    private var turnJob: Job? = null
    private var pendingSend: PendingSend? = null

    /** Opens the session once: the screen calls this again after a rotation, which does nothing. */
    fun start(options: SessionOptions) {
        if (turnJob != null) return
        this.options = options
        launchTurn { if (sessionId == null) openSession() else restoreSession() }
    }

    /** Opens the exercise again, or asks once more for the reply to the stored answer. */
    fun onRetry() {
        val current = _uiState.value
        if (current is SessionUiState.OpenFailed) {
            _uiState.value = SessionUiState.Opening
            launchTurn { retryOpen() }
            return
        }
        val id = sessionId
        if (id != null && current is SessionUiState.Content && current.failure != null) {
            pendingSend = PendingSend(current, answer = null)
            _uiState.value = current.copy(isSending = true, failure = null, unsentAnswer = null)
            launchTurn { applyOutcome(id, playTurn(id, answer = null)) }
        }
    }

    private suspend fun retryOpen() {
        val id = sessionId
        if (id == null) {
            openSession()
            return
        }
        val existing = getSessionSnapshot(id)
        when {
            existing == null || existing.status == SessionStatus.LEFT -> {
                sessionId = null
                openSession()
            }
            else -> {
                startSession.resume(existing.id)
                if (existing.items.isNotEmpty()) {
                    _uiState.value = existing.toContent()
                } else {
                    openSession()
                }
            }
        }
    }

    fun onSend(answer: String) {
        val id = sessionId
        val current = _uiState.value as? SessionUiState.Content
        val canSend =
            current != null &&
                !current.isSending &&
                !current.isFinished &&
                current.failure?.blocksSend != true
        if (id != null && canSend && answer.isNotBlank()) {
            pendingSend = PendingSend(current, answer)
            _uiState.value = current.withPendingAnswer(answer)
            launchTurn { applyOutcome(id, playTurn(id, answer)) }
        }
    }

    /** After a system kill: shows what is stored and calls nobody until Retry (AD-18). */
    private suspend fun restoreSession() {
        // A failed read throws: the id is kept and Retry reads again.
        val snapshot = sessionId?.let { getSessionSnapshot(it) }
        when {
            // Left or gone: this screen starts over.
            snapshot == null || snapshot.status == SessionStatus.LEFT -> {
                sessionId = null
                openSession()
            }
            else -> {
                startSession.resume(snapshot.id)
                _uiState.value =
                    if (snapshot.messages.isEmpty()) {
                        SessionUiState.OpenFailed(SessionFailure.NO_REPLY)
                    } else {
                        snapshot.toContent()
                    }
            }
        }
    }

    /** Back, or Repeat replacing this screen: the unfinished session is kept as Left. */
    public override fun onCleared() {
        cleared = true
        sessionId?.let { leaveSession(it) }
    }

    private suspend fun openSession() {
        val id =
            sessionId ?: run {
                val callerContext = currentCoroutineContext()
                if (cleared || !callerContext.isActive) throw CancellationException("Session left")
                val created =
                    withContext(NonCancellable) {
                        startSession(ExerciseType.LUECKENTEXT, options)
                    }
                if (cleared || !callerContext.isActive) {
                    leaveSession(created.id)
                    throw CancellationException("Session left")
                }
                sessionId = created.id
                if (created.leftAnother) _events.send(SessionUiEvent.ShowSavedToRecent)
                created.id
            }
        applyOutcome(id, playTurn(id, answer = null))
    }

    /** A thrown database or key-store error ends as a failed save, never a crash. */
    private fun launchTurn(turn: suspend () -> Unit) {
        turnJob =
            viewModelScope.launch {
                try {
                    turn()
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    onFailure(TurnFailure.SAVE_FAILED)
                }
            }
    }

    private suspend fun applyOutcome(
        sessionId: Long,
        outcome: TurnOutcome,
    ) {
        when (outcome) {
            TurnOutcome.Applied -> {
                // The turn is stored: a failed read below must not hand the answer back.
                pendingSend = null
                val snapshot =
                    getSessionSnapshot(sessionId) ?: return onFailure(TurnFailure.SAVE_FAILED)
                _uiState.value = snapshot.toContent()
                if (snapshot.isFinished) refreshSuggestions(sessionId)
            }
            is TurnOutcome.Failed -> onFailure(outcome.kind)
        }
    }

    /** Shows what is really stored; an answer that was not stored goes back to the composer. */
    private suspend fun onFailure(kind: TurnFailure) {
        val current = _uiState.value
        val send = pendingSend
        pendingSend = null
        val stored =
            if (current is SessionUiState.Content) {
                sessionId?.let { getSessionSnapshot.orNull(it) }?.toContent()
            } else {
                null
            }
        // With no send and no read, a stored turn is unreadable: Retry on OpenFailed reads again.
        if (current is SessionUiState.Content && (send != null || stored != null)) {
            val unsent = send?.answer?.takeIf { stored?.endsWithAnswer(it) != true }
            // A stored reply that only could not be read back is not a missing reply.
            val answered = stored != null && stored.failure == null
            _uiState.value =
                (stored ?: send?.before ?: current).afterFailure(
                    // Nothing new was stored, so what showed before still holds.
                    failure =
                        if (unsent != null) {
                            send.before.failure
                        } else {
                            kind.toSessionFailure().takeUnless { answered }
                        },
                    unsentAnswer = unsent,
                )
            // Only a lost result is worth a snackbar; the opening screen says it itself.
            val lost = send != null || !answered
            if (kind == TurnFailure.SAVE_FAILED && lost) _events.send(SessionUiEvent.ShowSaveFailed)
        } else {
            _uiState.value =
                SessionUiState.OpenFailed(
                    kind.takeIf { it != TurnFailure.SAVE_FAILED }?.toSessionFailure(),
                )
        }
    }

    private class PendingSend(
        val before: SessionUiState.Content,
        val answer: String?,
    )

    private companion object {
        const val SESSION_ID_KEY = "sessionId"
    }
}

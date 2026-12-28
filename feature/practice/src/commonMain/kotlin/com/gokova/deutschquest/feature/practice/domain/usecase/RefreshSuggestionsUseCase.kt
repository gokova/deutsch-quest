package com.gokova.deutschquest.feature.practice.domain.usecase

import com.gokova.deutschquest.core.ai.domain.SuggestionRequest
import com.gokova.deutschquest.core.ai.domain.TutorException
import com.gokova.deutschquest.core.ai.domain.TutorProvider
import com.gokova.deutschquest.feature.practice.domain.repository.SessionRepository
import com.gokova.deutschquest.feature.practice.domain.repository.SuggestionRepository
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch

/**
 * E01-REQ-33, 34, 57: after a finished session, asks for the next topic and focus chips in the
 * background. A failure changes nothing, so the previous chips stay.
 */
class RefreshSuggestionsUseCase(
    private val sessionRepository: SessionRepository,
    private val suggestionRepository: SuggestionRepository,
    private val tutorProvider: TutorProvider,
    private val scope: CoroutineScope,
) {
    private var activeJob: Job? = null

    operator fun invoke(sessionId: Long) {
        val previous = activeJob
        activeJob =
            scope.launch {
                previous?.cancelAndJoin()
                try {
                    refresh(sessionId)
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    // Chips are a convenience; the sheet keeps the old ones.
                }
            }
    }

    private suspend fun refresh(sessionId: Long) {
        val snapshot = sessionRepository.getSnapshot(sessionId) ?: return
        // The finished session's own topic counts as recent too, so no session id is excluded.
        val recent = sessionRepository.recentPracticeData(snapshot.exerciseType, NO_SESSION)
        val request =
            SuggestionRequest(
                levels = snapshot.options.levels,
                tutorLanguage = snapshot.tutorLanguage,
                recentTopics = recent.recentTopics,
                mistakeCategories = snapshot.grades.mapNotNull { it.mistakeCategory }.distinct(),
            )
        val result = tutorProvider.suggest(request)
        val suggestions = result.getOrNull()
        // A rejected reply is billed too (E01-REQ-52), and billed even if the chips are not saved.
        val billed = suggestions?.usage ?: (result.exceptionOrNull() as? TutorException)?.usage
        if (billed != null) sessionRepository.addTokens(sessionId, billed)
        if (suggestions != null) suggestionRepository.save(snapshot.exerciseType, suggestions)
    }

    private companion object {
        const val NO_SESSION = 0L
    }
}

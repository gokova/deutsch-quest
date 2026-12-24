package com.gokova.deutschquest.feature.practice

import com.gokova.deutschquest.core.ai.domain.PracticeData
import com.gokova.deutschquest.core.ai.domain.PracticeMode
import com.gokova.deutschquest.core.ai.domain.SessionOptions
import com.gokova.deutschquest.core.ai.domain.TutorError
import com.gokova.deutschquest.core.ai.domain.TutorException
import com.gokova.deutschquest.core.ai.domain.TutorReply
import com.gokova.deutschquest.core.ai.domain.TutorRequest
import com.gokova.deutschquest.core.ai.domain.TutorTurnRole
import com.gokova.deutschquest.core.ai.gemini.GeminiConfig
import com.gokova.deutschquest.core.ai.gemini.GeminiTutorProvider
import com.gokova.deutschquest.core.ai.gemini.TutorAttemptTrace
import com.gokova.deutschquest.core.model.ExerciseType
import com.gokova.deutschquest.core.model.Level
import com.gokova.deutschquest.core.model.TutorLanguage
import com.gokova.deutschquest.core.security.ApiKeyStore
import com.gokova.deutschquest.feature.practice.domain.TurnPolicy
import com.gokova.deutschquest.feature.practice.domain.model.LedgerItem
import com.gokova.deutschquest.feature.practice.domain.model.LedgerSnapshot
import com.gokova.deutschquest.feature.practice.domain.model.SessionMessage
import com.gokova.deutschquest.feature.practice.domain.model.SessionSnapshot
import com.gokova.deutschquest.feature.practice.domain.model.SessionStatus
import com.gokova.deutschquest.feature.practice.domain.model.TurnPolicyResult
import com.gokova.deutschquest.feature.practice.domain.usecase.toHistory
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assume
import org.junit.Test
import kotlin.math.ceil
import kotlin.time.Duration.Companion.milliseconds

/**
 * The AD-25 contract probe: real Lückentext opening replies from Gemini, graded by the real
 * [TurnPolicy]. Gated by `-PliveGemini` and the `GEMINI_API_KEY` environment variable so it
 * never runs in normal CI, and skips itself (does not fail the build) otherwise.
 *
 * Run it in steps, spending as few API calls as possible:
 * - `-PliveGemini -PgeminiReplies=1` (default) runs the smoke test: one opening call, and one
 *   scripted grading call if the opening is accepted.
 * - `-PgeminiReplies=3`, then `-PgeminiReplies=10` run the gate over that many replies; the
 *   gate needs 90% of them to pass (9/10 for AD-25).
 * - `-PgeminiModel=<id>` overrides the pinned model (default [GeminiConfig.MODEL_ID]).
 *
 * A reply only counts as a pass or a fail when Gemini actually answered. A 429, a 5xx or a
 * transport failure (timeout, DNS, TLS) is *inconclusive*: it never counts against the prompt,
 * and a run that cannot reach the gate because of it is skipped, not failed. A bad key, a
 * missing model, a 200 reply that does not parse, or a [TurnPolicy] rejection are real failures.
 * Every HTTP attempt is printed with its status, so the cause is visible in the test output.
 */
class LiveGeminiProbeTest {
    private val sessionPlans =
        listOf(
            listOf(Level.A1) to 6,
            listOf(Level.A1) to 8,
            listOf(Level.A2, Level.B1) to 10,
            listOf(Level.A1) to 8,
            listOf(Level.A2, Level.B1) to 6,
            listOf(Level.A1) to 10,
            listOf(Level.A2, Level.B1) to 8,
            listOf(Level.A1) to 6,
            listOf(Level.A2, Level.B1) to 10,
            listOf(Level.A1) to 8,
        )

    @Test
    fun smoke_oneOpeningReply_passesTurnPolicy() {
        val replyCount = (System.getProperty("geminiReplies")?.toIntOrNull() ?: 1)
        Assume.assumeTrue("Multi-reply probe covers geminiReplies > 1.", replyCount <= 1)
        runProbe(replyCount = 1)
    }

    @Test
    fun probe_openingReplies_passTurnPolicyOnFirstAttempt() {
        val rawCount = System.getProperty("geminiReplies")?.toIntOrNull() ?: 1
        Assume.assumeTrue("Smoke test already covers geminiReplies=1.", rawCount > 1)
        runProbe(rawCount.coerceIn(1, sessionPlans.size))
    }

    private fun runProbe(replyCount: Int) =
        runBlocking {
            val apiKey = System.getenv("GEMINI_API_KEY")
            val liveGemini = System.getProperty("liveGemini") ?: System.getenv("liveGemini")
            Assume.assumeTrue(
                "Set -PliveGemini and GEMINI_API_KEY to run the AD-25 live probe.",
                !apiKey.isNullOrBlank() && !liveGemini.isNullOrBlank(),
            )
            val model =
                System.getProperty("geminiModel")?.takeIf { it.isNotBlank() }
                    ?: GeminiConfig.MODEL_ID
            val attempts = mutableListOf<TutorAttemptTrace>()
            val provider =
                GeminiTutorProvider(
                    apiKeyStore = FixedKeyStore(apiKey!!),
                    modelId = model,
                    attemptListener = { trace ->
                        attempts.add(trace)
                        println("  http attempt ${trace.attempt}: ${describe(trace)}")
                    },
                )
            val tally = Tally()
            println("model=$model replies=$replyCount")

            for ((index, plan) in sessionPlans.take(replyCount).withIndex()) {
                val stop = probeOne(provider, index, plan.first, plan.second, tally)
                if (stop) break
                if (index < replyCount - 1) delay(SESSION_PACING_MILLIS.milliseconds)
            }

            val medianMs =
                tally.latenciesMs.sorted().let {
                    if (it.isEmpty()) 0L else it[it.size / 2]
                }
            println(
                "AD-25 probe: passed=${tally.passed} rejected=${tally.rejected} " +
                    "failed=${tally.failed} inconclusive=${tally.inconclusive} of $replyCount; " +
                    "medianLatencyMs=$medianMs; ruleRejects=${tally.ruleRejects}; " +
                    "HTTP calls used=${attempts.size}",
            )
            assertGate(tally, replyCount)
        }

    /** Runs one session's opening call and records the outcome; true when the run should stop. */
    private suspend fun probeOne(
        provider: GeminiTutorProvider,
        index: Int,
        levels: List<Level>,
        itemCount: Int,
        tally: Tally,
    ): Boolean {
        val mode = if (index % 2 == 0) PracticeMode.STANDARD else PracticeMode.HARD
        val options = SessionOptions(levels = levels, itemCount = itemCount, mode = mode)
        val request =
            TutorRequest(
                exerciseType = ExerciseType.LUECKENTEXT,
                options = options,
                practiceData = PracticeData(),
                tutorLanguage = TutorLanguage.ENGLISH,
                history = emptyList(),
            )
        val started = System.currentTimeMillis()
        val result = provider.reply(request)
        val tookMs = System.currentTimeMillis() - started
        val reply = result.getOrNull()
        var gradingRateLimited = false
        val verdict =
            if (reply != null) {
                tally.latenciesMs.add(tookMs)
                val outcome =
                    TurnPolicy().validate(
                        LedgerSnapshot(emptyList(), emptySet()),
                        options,
                        reply,
                    )
                if (outcome is TurnPolicyResult.Accept) {
                    tally.passed++
                    if (tally.passed == 1) {
                        gradingRateLimited =
                            probeScriptedGradingTurn(provider, options, reply, tally)
                    }
                    "PASS"
                } else {
                    val rule = (outcome as TurnPolicyResult.Reject).rule
                    tally.rejected++
                    tally.ruleRejects[rule] = (tally.ruleRejects[rule] ?: 0) + 1
                    "REJECTED by TurnPolicy: $rule"
                }
            } else {
                val error = (result.exceptionOrNull() as? TutorException)?.error
                classify(error, tally)
            }
        println(
            "session ${index + 1}: levels=$levels items=$itemCount mode=$mode -> $verdict " +
                "tokens(in/out)=${reply?.usage?.inputTokens}/${reply?.usage?.outputTokens} " +
                "latencyMs=$tookMs",
        )
        // A 429 means the quota is spent: more calls would only burn more of it.
        val openingRateLimited =
            result.exceptionOrNull().let {
                it is TutorException && it.error == TutorError.RateLimited
            }
        return openingRateLimited || gradingRateLimited
    }

    /**
     * One scripted grading turn on the first accepted opening, to check L5 to L9. A rejection or
     * a reply that does not parse fails the gate; an unanswered call stays inconclusive.
     * Returns true when Gemini responded with RateLimited so the caller halts further sessions.
     */
    private suspend fun probeScriptedGradingTurn(
        provider: GeminiTutorProvider,
        options: SessionOptions,
        opening: TutorReply,
        tally: Tally,
    ): Boolean {
        delay(SESSION_PACING_MILLIS.milliseconds)
        val snapshot = sessionAfter(options, opening)
        val request =
            TutorRequest(
                exerciseType = ExerciseType.LUECKENTEXT,
                options = options,
                practiceData = PracticeData(),
                tutorLanguage = TutorLanguage.ENGLISH,
                history = snapshot.toHistory(),
            )
        val result = provider.reply(request)
        val reply = result.getOrNull()
        val error = (result.exceptionOrNull() as? TutorException)?.error
        val ledger = LedgerSnapshot(items = snapshot.items, gradedItemIds = emptySet())
        val outcome = reply?.let { TurnPolicy().validate(ledger, options, it) }
        val unanswered = error == TutorError.Network || error == TutorError.RateLimited
        val graded = outcome is TurnPolicyResult.Accept && reply.grades.isNotEmpty()
        if (!unanswered && !graded) {
            tally.gradingFailure = outcome?.toString() ?: error.toString()
        }
        println("  scripted grading turn verdict: ${outcome ?: error}")
        return error == TutorError.RateLimited
    }

    /** The session as it stands once the opening is saved and the learner has answered. */
    private fun sessionAfter(
        options: SessionOptions,
        opening: TutorReply,
    ) = SessionSnapshot(
        id = 1L,
        exerciseType = ExerciseType.LUECKENTEXT,
        status = SessionStatus.ACTIVE,
        options = options,
        tutorLanguage = TutorLanguage.ENGLISH,
        pinnedText = opening.pinned,
        messages =
            listOf(
                SessionMessage(TutorTurnRole.TUTOR, opening.text),
                SessionMessage(TutorTurnRole.USER, "1: die, 2: falsch"),
            ),
        items = opening.items.map { LedgerItem(it.id, it.level) },
        grades = emptyList(),
    )

    /** Network and RateLimited are inconclusive; everything else Gemini said is a real failure. */
    private fun classify(
        error: TutorError?,
        tally: Tally,
    ): String =
        when (error) {
            TutorError.Network, TutorError.RateLimited -> {
                tally.inconclusive++
                "INCONCLUSIVE ($error: Gemini unreachable or throttled, see http attempts above)"
            }
            else -> {
                tally.failed++
                "FAILED ($error)"
            }
        }

    private fun assertGate(
        tally: Tally,
        replyCount: Int,
    ) {
        check(tally.gradingFailure == null) { "Grading turn failed: ${tally.gradingFailure}" }
        val required = ceil(replyCount * REQUIRED_PASS_RATE).toInt()
        val realFailures = tally.rejected + tally.failed
        check(realFailures <= replyCount - required) {
            "AD-25 gate failed: ${tally.passed}/$replyCount passed, $realFailures real failures " +
                "(${tally.rejected} policy rejections, ${tally.failed} errors), need >= $required"
        }
        Assume.assumeTrue(
            "Inconclusive: only ${tally.passed}/$replyCount passed and " +
            "${tally.inconclusive} calls " +
                "never got an answer (429/5xx/timeout). Retry later; this is not a prompt failure.",
            tally.passed >= required,
        )
    }

    private fun describe(trace: TutorAttemptTrace): String {
        val status = trace.httpStatus?.toString() ?: "no response"
        return "status=$status detail=${trace.detail}"
    }

    private class Tally {
        var passed = 0
        var rejected = 0
        var failed = 0
        var inconclusive = 0
        var gradingFailure: String? = null
        val latenciesMs = mutableListOf<Long>()
        val ruleRejects = mutableMapOf<String, Int>()
    }

    private class FixedKeyStore(
        private val key: String,
    ) : ApiKeyStore {
        override suspend fun load(): String = key

        override suspend fun save(key: String) = error("not used by the probe")

        override suspend fun clear() = error("not used by the probe")
    }

    private companion object {
        const val REQUIRED_PASS_RATE = 0.9

        // The key is on a billed project now, so the free tier's 5 requests per minute no
        // longer applies; a short pause is enough to stay polite.
        const val SESSION_PACING_MILLIS = 3000L
    }
}

package com.gokova.deutschquest.core.ai.gemini

/**
 * What one HTTP attempt to Gemini did, handed to a [TutorAttemptListener]. [httpStatus] is null
 * when no response arrived (timeout, DNS, TLS); [detail] is the transport exception, Gemini's
 * error message, the reply text of a successful response, or an unparseable body. The default
 * listener ignores it, so nothing is logged unless a caller (a diagnostic test) opts in (INV-7).
 */
data class TutorAttemptTrace(
    val attempt: Int,
    val httpStatus: Int?,
    val detail: String?,
)

fun interface TutorAttemptListener {
    fun onAttempt(trace: TutorAttemptTrace)
}

package com.gokova.deutschquest.core.ai.gemini

/** The pinned Gemini model id (AD-19). Changing it is a deliberate repo change, not a setting. */
object GeminiConfig {
    const val MODEL_ID: String = "gemini-3.5-flash-lite"
    const val BASE_URL: String = "https://generativelanguage.googleapis.com"
    const val API_KEY_HEADER: String = "x-goog-api-key"
    const val MAX_OUTPUT_TOKENS: Int = 4096
    const val THINKING_LEVEL: String = "MEDIUM"
    const val REQUEST_TIMEOUT_MILLIS: Long = 60_000L

    fun generateContentUrl(modelId: String = MODEL_ID): String =
        "$BASE_URL/v1beta/models/$modelId:generateContent"
}

package com.gokova.deutschquest.core.ai.gemini

import io.ktor.client.engine.HttpClientEngine

/** The platform's Ktor engine (OkHttp on Android, Darwin on iOS). */
expect fun platformHttpEngine(): HttpClientEngine

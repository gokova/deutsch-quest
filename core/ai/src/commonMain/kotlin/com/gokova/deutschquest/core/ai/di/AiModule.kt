package com.gokova.deutschquest.core.ai.di

import com.gokova.deutschquest.core.ai.domain.TutorProvider
import com.gokova.deutschquest.core.ai.gemini.GeminiTutorProvider
import com.gokova.deutschquest.core.ai.gemini.platformHttpEngine
import com.gokova.deutschquest.core.ai.prompt.PromptFrameBuilder
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val aiModule =
    module {
        single<HttpClientEngine> { platformHttpEngine() }
        factoryOf(::PromptFrameBuilder)
        // Not singleOf: Koin would ask for every constructor parameter, ignoring Kotlin defaults.
        single<TutorProvider> {
            GeminiTutorProvider(apiKeyStore = get(), promptFrameBuilder = get(), engine = get())
        }
    }

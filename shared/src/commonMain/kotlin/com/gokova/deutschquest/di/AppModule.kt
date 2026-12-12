package com.gokova.deutschquest.di

import com.gokova.deutschquest.feature.template.di.templateFeatureModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

val appModules =
    listOf(
        templateFeatureModule,
    )

fun initKoin(config: KoinAppDeclaration? = null) {
    try {
        startKoin {
            config?.invoke(this)
            modules(appModules)
        }
    } catch (_: Exception) {
        // Koin already started
    }
}

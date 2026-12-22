package com.gokova.deutschquest.di

import org.koin.core.KoinApplication

class IosAppModulesTest : AppModulesContract() {
    override fun KoinApplication.configurePlatform() = Unit
}

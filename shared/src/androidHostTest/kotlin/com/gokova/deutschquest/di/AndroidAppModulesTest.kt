package com.gokova.deutschquest.di

import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.KoinApplication
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class AndroidAppModulesTest : AppModulesContract() {
    override fun KoinApplication.configurePlatform() {
        androidContext(RuntimeEnvironment.getApplication())
    }
}

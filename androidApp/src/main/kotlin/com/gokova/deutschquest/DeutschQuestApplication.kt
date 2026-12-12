package com.gokova.deutschquest

import android.app.Application
import com.gokova.deutschquest.di.initKoin
import org.koin.android.ext.koin.androidContext

class DeutschQuestApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@DeutschQuestApplication)
        }
    }
}

package com.gokova.deutschquest.core.database

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import org.koin.android.ext.koin.androidContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import kotlin.test.AfterTest

/** The round trips on a device, through the production module, driver and database file. */
class BundledDriverDatabaseTest : DatabaseRoundTripContract() {
    private var koinApp: KoinApplication? = null

    override fun createDatabase(): AppDatabase {
        val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase("deutschquest.db")
        val app =
            koinApplication {
                androidContext(context)
                modules(databaseModule)
            }
        koinApp = app
        return app.koin.get()
    }

    @AfterTest
    fun closeKoin() {
        koinApp?.close()
    }
}

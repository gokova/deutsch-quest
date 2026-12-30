package com.gokova.deutschquest.core.database

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class AndroidDatabaseRoundTripTest : DatabaseRoundTripContract() {
    // In memory, because the bundled driver has no native library on the host.
    // BundledDriverDatabaseTest runs the production driver and file on a device.
    override fun createDatabase(): AppDatabase =
        buildAppDatabase(
            builder =
                Room.inMemoryDatabaseBuilder<AppDatabase>(
                    RuntimeEnvironment.getApplication(),
                ),
            driver = AndroidSQLiteDriver(),
        )
}

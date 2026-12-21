package com.gokova.deutschquest.core.database

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class AndroidDatabaseRoundTripTest : DatabaseRoundTripContract() {
    // TODO: this uses an in-memory AndroidSQLiteDriver because the bundled driver has no native
    //  library on the Android host, so the production driver and the file path in
    //  databaseModule are never run by a test. Story 1b (first real use of the database) must
    //  add a file-backed round trip or an instrumented test, as soon as a loadable driver exists.
    override fun createDatabase(): AppDatabase =
        buildAppDatabase(
            builder = Room.inMemoryDatabaseBuilder<AppDatabase>(RuntimeEnvironment.getApplication()),
            driver = AndroidSQLiteDriver(),
        )
}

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
    //  databaseModule are never run by a test. Re-checked in story 1b, the first real use of
    //  the database (SessionRepositoryImplTest hits the same gap): still no loadable native
    //  SQLite on this host. Needs a file-backed round trip, or an androidDeviceTest, once a
    //  loadable driver exists or an emulator/device run is wired into CI.
    override fun createDatabase(): AppDatabase =
        buildAppDatabase(
            builder =
                Room.inMemoryDatabaseBuilder<AppDatabase>(
                    RuntimeEnvironment.getApplication(),
                ),
            driver = AndroidSQLiteDriver(),
        )
}

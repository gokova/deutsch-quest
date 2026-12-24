package com.gokova.deutschquest.core.database

import androidx.room3.Room

class IosDatabaseRoundTripTest : DatabaseRoundTripContract() {
    override fun createDatabase(): AppDatabase =
        buildAppDatabase(Room.inMemoryDatabaseBuilder<AppDatabase>())
}

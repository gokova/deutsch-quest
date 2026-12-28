package com.gokova.deutschquest.core.database

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.gokova.deutschquest.core.database.dao.ExerciseItemDao
import com.gokova.deutschquest.core.database.dao.GradedAnswerDao
import com.gokova.deutschquest.core.database.dao.MessageDao
import com.gokova.deutschquest.core.database.dao.SessionDao
import com.gokova.deutschquest.core.database.dao.SuggestionCacheDao
import com.gokova.deutschquest.core.database.dao.WordCandidateDao
import com.gokova.deutschquest.core.database.entity.ExerciseItemEntity
import com.gokova.deutschquest.core.database.entity.GradedAnswerEntity
import com.gokova.deutschquest.core.database.entity.MessageEntity
import com.gokova.deutschquest.core.database.entity.SessionEntity
import com.gokova.deutschquest.core.database.entity.SuggestionCacheEntity
import com.gokova.deutschquest.core.database.entity.WordCandidateEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/**
 * The app's one database (AD-2). It has no migrations: until the first version tag a schema
 * change wipes it (AD-11).
 */
@Database(
    entities = [
        SessionEntity::class,
        MessageEntity::class,
        ExerciseItemEntity::class,
        GradedAnswerEntity::class,
        WordCandidateEntity::class,
        SuggestionCacheEntity::class,
    ],
    version = 2,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao

    abstract fun messageDao(): MessageDao

    abstract fun exerciseItemDao(): ExerciseItemDao

    abstract fun gradedAnswerDao(): GradedAnswerDao

    abstract fun wordCandidateDao(): WordCandidateDao

    abstract fun suggestionCacheDao(): SuggestionCacheDao
}

// The Room compiler generates the actual implementations.
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

/**
 * Finishes a platform builder with the settings every platform shares. Only tests pass another
 * [driver]: the bundled SQLite library has no native build for Android host tests.
 */
fun buildAppDatabase(
    builder: RoomDatabase.Builder<AppDatabase>,
    driver: SQLiteDriver = BundledSQLiteDriver(),
): AppDatabase =
    builder
        .setDriver(driver)
        .setQueryCoroutineContext(Dispatchers.IO)
        .fallbackToDestructiveMigration(dropAllTables = true)
        .build()

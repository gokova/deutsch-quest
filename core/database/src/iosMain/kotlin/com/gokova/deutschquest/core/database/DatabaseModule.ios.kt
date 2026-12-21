package com.gokova.deutschquest.core.database

import androidx.room3.Room
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

private const val DATABASE_NAME = "deutschquest.db"

actual val databaseModule: Module =
    module {
        single { buildAppDatabase(Room.databaseBuilder<AppDatabase>(name = databasePath())) }
    }

@OptIn(ExperimentalForeignApi::class)
internal fun databasePath(): String {
    val directory =
        NSFileManager.defaultManager.URLForDirectory(
            directory = NSDocumentDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        )
    return requireNotNull(directory?.path) + "/" + DATABASE_NAME
}

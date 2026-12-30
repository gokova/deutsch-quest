package com.gokova.deutschquest.core.database

import androidx.room3.Room
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSError
import platform.Foundation.NSFileManager
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

private const val DATABASE_NAME = "deutschquest.db"

actual val databaseModule: Module =
    module {
        single { buildAppDatabase(Room.databaseBuilder<AppDatabase>(name = databasePath())) }
    }

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal fun databasePath(): String = privateDirectory() + "/" + DATABASE_NAME

/** A folder in Application Support that iCloud and device backups skip. */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun privateDirectory(): String =
    memScoped {
        val error = alloc<ObjCObjectVar<NSError?>>()
        val manager = NSFileManager.defaultManager
        val support =
            manager.URLForDirectory(
                directory = NSApplicationSupportDirectory,
                inDomain = NSUserDomainMask,
                appropriateForURL = null,
                create = true,
                error = error.ptr,
            )
        val folder =
            checkNotNull(support?.URLByAppendingPathComponent("private", isDirectory = true)) {
                "No Application Support folder: ${error.value?.localizedDescription}"
            }
        check(manager.createDirectoryAtURL(folder, true, null, error.ptr)) {
            "Cannot create the data folder: ${error.value?.localizedDescription}"
        }
        check(folder.setResourceValue(true, NSURLIsExcludedFromBackupKey, error.ptr)) {
            "Cannot exclude the data folder from backup: ${error.value?.localizedDescription}"
        }
        checkNotNull(folder.path)
    }

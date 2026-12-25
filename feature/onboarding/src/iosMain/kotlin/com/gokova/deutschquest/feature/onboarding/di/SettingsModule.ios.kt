package com.gokova.deutschquest.feature.onboarding.di

import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path.Companion.toPath
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

actual val settingsDataStoreModule: Module =
    module {
        bindSettingsDataStore { settingsDataStorePath().toPath() }
    }

@OptIn(ExperimentalForeignApi::class)
internal fun settingsDataStorePath(): String {
    val directory =
        NSFileManager.defaultManager.URLForDirectory(
            directory = NSDocumentDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        )
    return requireNotNull(directory?.path) + "/" + SETTINGS_DATASTORE_FILE_NAME
}

package com.gokova.deutschquest.feature.onboarding.di

import okio.Path.Companion.toPath
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module
import java.io.File

actual val settingsDataStoreModule: Module =
    module {
        bindSettingsDataStore {
            File(androidContext().filesDir, SETTINGS_DATASTORE_FILE_NAME)
                .absolutePath
                .toPath()
        }
    }

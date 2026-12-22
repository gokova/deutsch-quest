package com.gokova.deutschquest.core.security

import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module
import java.io.File

internal const val API_KEY_FILE_NAME = "api_key.bin"

actual val securityModule: Module =
    module {
        single<ApiKeyStore> {
            AndroidKeystoreApiKeyStore(File(androidContext().filesDir, API_KEY_FILE_NAME))
        }
    }

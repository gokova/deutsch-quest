package com.gokova.deutschquest.core.security

import org.koin.core.module.Module
import org.koin.dsl.module

actual val securityModule: Module =
    module {
        single<ApiKeyStore> { KeychainApiKeyStore() }
    }

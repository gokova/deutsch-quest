package com.gokova.deutschquest.core.database

import org.koin.core.module.Module

/** Koin module that opens the one [AppDatabase] at the platform's database path. */
expect val databaseModule: Module

package com.gokova.deutschquest.core.database

import androidx.room3.Room
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

private const val DATABASE_NAME = "deutschquest.db"

actual val databaseModule: Module =
    module {
        single {
            val context = androidContext().applicationContext
            buildAppDatabase(
                Room.databaseBuilder<AppDatabase>(
                    context = context,
                    name = context.getDatabasePath(DATABASE_NAME).absolutePath,
                ),
            )
        }
    }

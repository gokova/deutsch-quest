@file:OptIn(ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)

package com.gokova.deutschquest.core.database

import com.gokova.deutschquest.core.database.entity.SessionEntity
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.test.runTest
import org.koin.dsl.koinApplication
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IosDatabaseModuleTest {
    @BeforeTest
    @AfterTest
    fun deleteDatabaseFiles() {
        val base = databasePath()
        listOf(base, "$base-wal", "$base-shm").forEach { path ->
            NSFileManager.defaultManager.removeItemAtPath(path, error = null)
        }
    }

    @Test
    fun databaseModule_opensFileBackedDatabaseAndRoundTripsSession() =
        runTest {
            val app = koinApplication { modules(databaseModule) }
            val database = app.koin.get<AppDatabase>()
            try {
                val entry =
                    SessionEntity(
                        exerciseType = "LUECKENTEXT",
                        status = "ACTIVE",
                        levels = "A1",
                        itemCount = 8,
                        mode = "STANDARD",
                        focus = null,
                        topicChoice = null,
                        harder = false,
                        tutorLanguage = "EN",
                        topic = "",
                        targetWords = "",
                        pinnedText = "",
                        openKind = "COLD",
                        openedAt = 1_000L,
                        startedAt = 1_100L,
                        firstQuestionAt = null,
                        finishedAt = null,
                        leftCount = 0,
                        resumedCount = 0,
                        inputTokens = 0L,
                        outputTokens = 0L,
                        activeSeconds = 0L,
                        lastActionAt = 1_100L,
                    )
                val id = database.sessionDao().insert(entry)
                assertEquals(entry.copy(id = id), database.sessionDao().get(id))
            } finally {
                database.close()
                app.close()
            }
        }

    @Test
    fun dataFile_sitsInApplicationSupport() {
        assertTrue("/Library/Application Support/private/" in databasePath())
    }

    @Test
    fun dataFolder_isExcludedFromBackup() =
        memScoped {
            val path = databasePath().substringBeforeLast('/')
            val folder = NSURL.fileURLWithPath(path, isDirectory = true)
            val excluded = alloc<ObjCObjectVar<Any?>>()

            folder.getResourceValue(excluded.ptr, NSURLIsExcludedFromBackupKey, null)

            assertEquals(true, excluded.value as? Boolean)
        }
}

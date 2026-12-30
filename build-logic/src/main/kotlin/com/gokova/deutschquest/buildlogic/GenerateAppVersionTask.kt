package com.gokova.deutschquest.buildlogic

import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/** Writes `AppVersion.kt` for the Settings version row. */
abstract class GenerateAppVersionTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val versionFile: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val versionName =
            parseVersionProperties(versionFile.get().asFile.readText())
                .getValue("MARKETING_VERSION")
        val target =
            outputDir
                .get()
                .dir("com/gokova/deutschquest/feature/onboarding")
                .file("AppVersion.kt")
                .asFile
        target.parentFile.mkdirs()
        target.writeText(
            """
            package com.gokova.deutschquest.feature.onboarding

            /** App version read at build time from `version.properties`. */
            object AppVersion {
                const val VERSION_NAME: String = "$versionName"
            }
            """.trimIndent() + "\n",
        )
    }
}

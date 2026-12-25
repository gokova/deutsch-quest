import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

abstract class GenerateAppVersionTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val versionFile: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val versionName =
            versionFile
                .get()
                .asFile
                .readLines()
                .firstNotNullOf { line ->
                    val parts = line.split("=", limit = 2)
                    if (parts.size == 2 && parts[0].trim() == "MARKETING_VERSION") {
                        parts[1].trim()
                    } else {
                        null
                    }
                }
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

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

compose.resources {
    packageOfResClass = "com.gokova.deutschquest.feature.onboarding.generated.resources"
}

val generateAppVersion =
    tasks.register<GenerateAppVersionTask>("generateAppVersion") {
        versionFile.set(rootProject.layout.projectDirectory.file("version.properties"))
        outputDir.set(layout.buildDirectory.dir("generated/appVersion/kotlin"))
    }

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    )
    android {
        namespace = "com.gokova.deutschquest.feature.onboarding"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
    }
    sourceSets {
        commonMain {
            kotlin.srcDir(generateAppVersion.flatMap { it.outputDir })
        }
        commonMain.dependencies {
            implementation(project(":core:ui"))
            implementation(project(":core:security"))

            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.materialIconsExtended)

            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)

            implementation(libs.androidx.navigation.compose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)

            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)

            implementation(libs.androidx.datastore.preferences.core)
            implementation(libs.okio)
        }
        androidMain.dependencies {
            implementation(libs.compose.uiTooling)
            implementation(libs.koin.android)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.compose.uiTest)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.robolectric)
            implementation(libs.androidx.compose.uiTestManifest)
        }
    }
}

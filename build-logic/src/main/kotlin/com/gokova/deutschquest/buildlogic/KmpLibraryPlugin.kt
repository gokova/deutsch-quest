package com.gokova.deutschquest.buildlogic

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** The setup every Kotlin Multiplatform library module shares (AD-29). */
class KmpLibraryPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("kotlinMultiplatform"))
            pluginManager.apply(libs.pluginId("androidMultiplatformLibrary"))
            pluginManager.apply(DetektPlugin::class.java)
            configureTargets()
            registerTestTask()
        }
    }

    private fun Project.configureTargets() {
        val catalog = libs
        val modulePackage = "com.gokova.deutschquest" + path.replace(':', '.')
        extensions.configure(KotlinMultiplatformExtension::class.java) {
            iosArm64()
            iosSimulatorArm64()
            targets.withType(KotlinMultiplatformAndroidLibraryTarget::class.java).configureEach {
                namespace = modulePackage
                compileSdk = catalog.intVersion("android-compileSdk")
                minSdk = catalog.intVersion("android-minSdk")
                compilerOptions.jvmTarget.set(JvmTarget.JVM_11)
                withHostTest { isIncludeAndroidResources = true }
            }
        }
    }

    // `./gradlew test` finds this task by name, so the root needs no cross-project setup.
    private fun Project.registerTestTask() {
        val hostTests = tasks.matching { it.name == "testAndroidHostTest" }
        tasks.register("test") {
            group = "verification"
            description = "Runs the unit tests of this module."
            dependsOn(hostTests)
        }
    }
}

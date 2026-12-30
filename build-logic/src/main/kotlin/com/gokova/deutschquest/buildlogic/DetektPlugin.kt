package com.gokova.deutschquest.buildlogic

import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project

/** Detekt with the repo config and the Compose rules. */
class DetektPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("detekt"))
            extensions.configure(DetektExtension::class.java) {
                config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
                buildUponDefaultConfig = true
            }
            tasks.withType(Detekt::class.java).configureEach {
                jvmTarget = "11"
                setSource(
                    files(
                        "src/main/kotlin",
                        "src/main/java",
                        "src/commonMain/kotlin",
                        "src/androidMain/kotlin",
                        "src/iosMain/kotlin",
                    ),
                )
            }
            dependencies.add("detektPlugins", libs.findLibrary("detekt-compose-rules").get())
        }
    }
}

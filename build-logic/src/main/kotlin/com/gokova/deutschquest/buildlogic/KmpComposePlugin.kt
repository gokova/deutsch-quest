package com.gokova.deutschquest.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project

/** Compose Multiplatform and the Compose compiler for a library module. */
class KmpComposePlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(libs.pluginId("composeMultiplatform"))
            pluginManager.apply(libs.pluginId("composeCompiler"))
        }
    }
}

package com.gokova.deutschquest.buildlogic

import org.gradle.api.Project
import org.gradle.api.provider.Provider

/** The one reader of `version.properties`. */
fun parseVersionProperties(text: String): Map<String, String> =
    text
        .lineSequence()
        .mapNotNull { line ->
            val parts = line.split("=", limit = 2)
            if (parts.size == 2) parts[0].trim() to parts[1].trim() else null
        }.toMap()

/** The root `version.properties`, tracked as a configuration cache input. */
fun Project.versionProperties(): Provider<Map<String, String>> =
    providers
        .fileContents(isolated.rootProject.projectDirectory.file("version.properties"))
        .asText
        .map(::parseVersionProperties)

plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.androidxRoom3) apply false
    alias(libs.plugins.detekt) apply false
}

val catalog = libs

subprojects {
    pluginManager.apply(
        catalog.plugins.detekt
            .get()
            .pluginId,
    )

    configure<io.gitlab.arturbosch.detekt.extensions.DetektExtension> {
        config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
        buildUponDefaultConfig = true
    }

    tasks.withType<io.gitlab.arturbosch.detekt.Detekt>().configureEach {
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

    dependencies {
        "detektPlugins"(catalog.detekt.compose.rules)
    }
}

val rootTest =
    tasks.register("test") {
        group = "verification"
        description = "Runs all unit tests across all modules."
    }

subprojects {
    tasks.matching { it.name in listOf("testAndroidHostTest", "testDebugUnitTest") }.all {
        rootTest.configure {
            dependsOn(this@all)
        }
    }
}

import com.gokova.deutschquest.buildlogic.GenerateAppVersionTask

plugins {
    alias(libs.plugins.deutschquestKmpLibrary)
    alias(libs.plugins.deutschquestKmpCompose)
    alias(libs.plugins.kotlinSerialization)
}

compose.resources {
    packageOfResClass = "com.gokova.deutschquest.feature.onboarding.generated.resources"
}

val generateAppVersion =
    tasks.register<GenerateAppVersionTask>("generateAppVersion") {
        versionFile.set(isolated.rootProject.projectDirectory.file("version.properties"))
        outputDir.set(layout.buildDirectory.dir("generated/appVersion/kotlin"))
    }

kotlin {
    android {
        androidResources {
            enable = true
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

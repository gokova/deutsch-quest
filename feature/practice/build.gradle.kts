import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

compose.resources {
    packageOfResClass = "com.gokova.deutschquest.feature.practice.generated.resources"
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    )
    android {
        namespace = "com.gokova.deutschquest.feature.practice"
        compileSdk =
            libs.versions.android.compileSdk
                .get()
                .toInt()
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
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
        commonMain.dependencies {
            implementation(project(":core:ui"))
            implementation(project(":core:model"))
            implementation(project(":core:ai"))
            implementation(project(":core:database"))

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
        }
        androidMain.dependencies {
            implementation(libs.compose.uiTooling)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.compose.uiTest)
        }
        getByName("androidHostTest").dependencies {
            implementation(project(":core:security"))
            implementation(libs.robolectric)
            implementation(libs.androidx.compose.uiTestManifest)
        }
    }
}

tasks.withType<Test>().configureEach {
    // The live probe and the guardrail set call Gemini for real.
    val liveRuns = listOf("liveGemini", "guardrail").filter { project.hasProperty(it) }
    if (liveRuns.isNotEmpty()) {
        liveRuns.forEach { systemProperty(it, "true") }
        // A live run must always hit the network, never be skipped as up to date.
        outputs.upToDateWhen { false }
        // Print the per-call lines in the Gradle console, not only in the HTML report.
        testLogging {
            showStandardStreams = true
            events("passed", "skipped", "failed")
        }
        project.findProperty("GEMINI_API_KEY")?.let { environment("GEMINI_API_KEY", it) }
    }
    listOf("geminiReplies", "geminiModel").forEach { name ->
        project.findProperty(name)?.let { systemProperty(name, it.toString()) }
    }
}

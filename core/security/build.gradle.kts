import org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeSimulatorTest

plugins {
    alias(libs.plugins.deutschquestKmpLibrary)
}

kotlin {
    iosSimulatorArm64().binaries.getTest("DEBUG").linkerOpts(
        // The Keychain refuses a binary without entitlements (status -34018); the simulator reads
        // them from this section of the test executable.
        "-Wl,-sectcreate,__TEXT,__entitlements,${file("keychain-test.entitlements").absolutePath}"
    )
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.koin.core)
        }
        androidMain.dependencies {
            implementation(libs.koin.android)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.robolectric)
        }
    }
}

// The Keychain needs a booted simulator; the default standalone mode has none (status -25291).
// CI boots one and passes its id; locally the default stays.
System.getenv("IOS_SIM_DEVICE")?.let { simulator ->
    tasks.withType<KotlinNativeSimulatorTest>().configureEach {
        standalone.set(false)
        device.set(simulator)
    }
}

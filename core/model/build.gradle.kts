plugins {
    alias(libs.plugins.deutschquestKmpLibrary)
}

kotlin {
    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

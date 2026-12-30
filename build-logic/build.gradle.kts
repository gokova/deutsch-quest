plugins {
    `kotlin-dsl`
}

// Only compiled against: the root build script puts these plugins on the classpath.
dependencies {
    compileOnly(libs.android.gradleApi)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.detekt.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("kmpLibrary") {
            id = "deutschquest.kmp.library"
            implementationClass = "com.gokova.deutschquest.buildlogic.KmpLibraryPlugin"
        }
        register("kmpCompose") {
            id = "deutschquest.kmp.compose"
            implementationClass = "com.gokova.deutschquest.buildlogic.KmpComposePlugin"
        }
        register("detekt") {
            id = "deutschquest.detekt"
            implementationClass = "com.gokova.deutschquest.buildlogic.DetektPlugin"
        }
    }
}

plugins {
    alias(libs.plugins.lmsKmpLibraryPlugin)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.decompose.core)
            api(libs.decompose.extensions.compose)
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.serialization.json)

            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.ui)
        }
    }
}

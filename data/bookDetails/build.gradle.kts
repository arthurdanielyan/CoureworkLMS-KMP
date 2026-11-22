plugins {
    alias(libs.plugins.lmsKmpLibraryPlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)

            implementation(projects.core.utils)
            implementation(projects.data.common)
            implementation(projects.domain.common)
            implementation(projects.domain.bookDetails)
        }
    }
}

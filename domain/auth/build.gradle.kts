plugins {
    alias(libs.plugins.lmsKmpLibraryPlugin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)

            implementation(projects.domain.user)
        }
    }
}

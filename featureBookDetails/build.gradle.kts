plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)
            implementation(libs.paging.compose)
            implementation(libs.navigation.compose)

            implementation(projects.corePresentation)
            implementation(projects.utils)
            implementation(projects.domain)
        }
    }
}

plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.navigation.compose)
            implementation(libs.kotlinx.serialization.json)

            implementation(projects.domain)
            implementation(projects.utils)
            implementation(projects.corePresentation)
            implementation(projects.featureSearchBooks)
            implementation(projects.featureMyAddedBooks)
            implementation(projects.featureFavorites)
        }
    }
}

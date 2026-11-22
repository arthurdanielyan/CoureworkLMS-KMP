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

            implementation(projects.domain.user)
            implementation(projects.core.ui)
            implementation(projects.core.presentation)
            implementation(projects.core.utils)
            implementation(projects.featureSearchBooks)
            implementation(projects.featureMyAddedBooks)
            implementation(projects.featureFavorites)
        }
    }
}

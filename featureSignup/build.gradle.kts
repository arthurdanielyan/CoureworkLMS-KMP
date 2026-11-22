plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.navigation.compose)

            implementation(projects.corePresentation)
            implementation(projects.utils)
            implementation(projects.domain)
            implementation(projects.featureHome)
        }
    }
}

plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.paging.compose)

            implementation(projects.utils)
            implementation(projects.domain)
            implementation(projects.corePresentation)
            implementation(projects.featureBookDetails)
            implementation(projects.featureEditBook)
        }
    }
}

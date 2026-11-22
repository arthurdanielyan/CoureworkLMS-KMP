plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.paging.compose)

            implementation(projects.domain)
            implementation(projects.utils)
            implementation(projects.corePresentation)
            implementation(projects.featureEditBook)
            implementation(projects.featureBookDetails)
        }
    }
}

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

            implementation(projects.core.ui)
            implementation(projects.core.presentation)
            implementation(projects.core.utils)
            implementation(projects.domain.common)
            implementation(projects.domain.user)
            implementation(projects.domain.books)
            implementation(projects.domain.bookDetails)
            implementation(projects.featureBookDetails)
            implementation(projects.featureEditBook)
        }
    }
}

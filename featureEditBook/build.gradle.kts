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
            implementation(libs.filekit.dialogs)

            implementation(projects.core.ui)
            implementation(projects.core.presentation)
            implementation(projects.core.utils)
            implementation(projects.domain.bookDetails)
        }
    }
}

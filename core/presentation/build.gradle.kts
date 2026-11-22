plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.ui)

            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)

            api(libs.koin.core)
            api(libs.koin.compose)
            api(libs.koin.compose.viewmodel)
            api(libs.navigation.compose)

            implementation(libs.kotlinx.serialization.json)
            implementation(libs.paging.compose)

            implementation(projects.core.utils)
            implementation(projects.domain.common)
            implementation(projects.domain.books)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.coursework.lms.core.presentation.resources"
    generateResClass = auto
}

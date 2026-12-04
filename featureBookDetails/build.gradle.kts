plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.kotlinx.datetime)

            implementation(projects.core.decompose)
            implementation(projects.core.ui)
            implementation(projects.core.presentation)
            implementation(projects.core.utils)
            implementation(projects.domain.common)
            implementation(projects.domain.books)
            implementation(projects.domain.bookDetails)
            implementation(projects.domain.reservations)
            implementation(projects.domain.user)
            implementation(projects.root.api)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

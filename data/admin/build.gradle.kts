plugins {
    alias(libs.plugins.lmsKmpLibraryPlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)
            implementation(libs.ktor.client.core)

            implementation(projects.core.utils)
            implementation(projects.data.common)
            implementation(projects.domain.common)
            implementation(projects.domain.user)
            implementation(projects.domain.admin)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

plugins {
    alias(libs.plugins.lmsKmpLibraryPlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)

            implementation(projects.core.utils)
            implementation(projects.network)
            implementation(projects.data.tokenStore.api)
            implementation(projects.domain.auth)
        }
    }
}

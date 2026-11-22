plugins {
    alias(libs.plugins.lmsKmpLibraryPlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.datastore.preferences.core)
            implementation(libs.ktor.client.core)

            api(projects.data.tokenStore.api)
            implementation(projects.network)
            implementation(projects.domain.common)
            implementation(projects.domain.auth)
            implementation(projects.core.utils)
        }
    }
}

plugins {
    alias(libs.plugins.lmsKmpLibraryPlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.kotlinx.serialization.json)

            api(projects.core.paging)
            api(projects.core.utils)
            implementation(projects.network)
            implementation(projects.domain.common)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

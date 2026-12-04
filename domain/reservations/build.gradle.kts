plugins {
    alias(libs.plugins.lmsKmpLibraryPlugin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.datetime)

            implementation(projects.core.utils)
            api(projects.core.paging)
            api(projects.domain.common)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

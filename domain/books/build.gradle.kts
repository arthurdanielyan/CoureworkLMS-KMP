plugins {
    alias(libs.plugins.lmsKmpLibraryPlugin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)

            api(projects.core.paging)
            api(projects.domain.common)
            implementation(projects.core.utils)
            implementation(projects.domain.bookDetails)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

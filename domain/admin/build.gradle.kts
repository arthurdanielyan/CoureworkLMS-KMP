plugins {
    alias(libs.plugins.lmsKmpLibraryPlugin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            api(libs.kotlinx.datetime)

            api(projects.core.paging)
            api(projects.domain.common)
            api(projects.domain.user)
        }
    }
}

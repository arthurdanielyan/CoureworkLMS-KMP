plugins {
    alias(libs.plugins.lmsKmpLibraryPlugin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)

            api(projects.core.paging)
            api(projects.domain.common)
            implementation(projects.domain.bookDetails)
        }
    }
}

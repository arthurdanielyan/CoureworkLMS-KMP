plugins {
    alias(libs.plugins.lmsKmpLibraryPlugin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)

            implementation(projects.data.common)
            implementation(projects.domain.common)
            implementation(projects.domain.books)
            implementation(projects.domain.bookDetails)
        }
        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
        }
    }
}

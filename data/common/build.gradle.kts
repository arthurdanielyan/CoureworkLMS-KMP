plugins {
    alias(libs.plugins.lmsKmpLibraryPlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.serialization.json)

            api(projects.core.paging)
            implementation(projects.domain.common)
            implementation(projects.domain.books)
            implementation(projects.domain.bookDetails)
        }
    }
}

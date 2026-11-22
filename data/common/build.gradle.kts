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
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

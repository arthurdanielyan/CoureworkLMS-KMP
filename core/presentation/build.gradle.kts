plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.ui)

            api(libs.koin.core)

            implementation(libs.kotlinx.serialization.json)
            api(libs.kotlinx.datetime)

            api(projects.core.paging)
            implementation(projects.core.utils)
            implementation(projects.domain.common)
            implementation(projects.domain.books)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.coursework.lms.core.presentation.resources"
    generateResClass = auto
}

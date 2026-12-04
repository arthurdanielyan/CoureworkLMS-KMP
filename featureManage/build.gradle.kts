plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)

            implementation(projects.core.decompose)
            implementation(projects.core.ui)
            implementation(projects.core.presentation)
            implementation(projects.core.utils)
            implementation(projects.domain.common)
            implementation(projects.domain.user)
            implementation(projects.domain.admin)
            implementation(projects.domain.bookDetails)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

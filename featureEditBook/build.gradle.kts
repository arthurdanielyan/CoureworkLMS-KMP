plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.filekit.dialogs)

            implementation(projects.core.decompose)
            implementation(projects.core.ui)
            implementation(projects.core.presentation)
            implementation(projects.core.utils)
            implementation(projects.domain.bookDetails)
            implementation(projects.domain.books)
            implementation(projects.domain.user)
            implementation(projects.root.api)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

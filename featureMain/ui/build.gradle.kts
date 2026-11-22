plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.featureMain.api)
            implementation(projects.core.decompose)
            implementation(projects.core.ui)
            implementation(projects.core.presentation)
            implementation(projects.featureSearchBooks)
            implementation(projects.featureFavorites)
            implementation(projects.featureMyAddedBooks)
        }
    }
}

compose.resources {
    packageOfResClass = "com.coursework.lms.featureMain.ui.resources"
    generateResClass = auto
}

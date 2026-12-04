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
            implementation(projects.featureReservations)
            implementation(projects.featureCirculation)
            implementation(projects.featureManage)
            implementation(projects.featureProfile)
        }
    }
}

compose.resources {
    packageOfResClass = "com.coursework.lms.featureMain.ui.resources"
    generateResClass = auto
}

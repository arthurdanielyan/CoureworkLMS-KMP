plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)

            api(projects.featureMain.api)
            implementation(projects.core.decompose)
            implementation(projects.core.presentation)
            implementation(projects.core.utils)
            implementation(projects.domain.auth)
            implementation(projects.domain.user)
            implementation(projects.domain.notifications)
            implementation(projects.root.api)
            implementation(projects.featureSearchBooks)
            implementation(projects.featureFavorites)
            implementation(projects.featureMyAddedBooks)
            implementation(projects.featureReservations)
            implementation(projects.featureCirculation)
            implementation(projects.featureManage)
            implementation(projects.featureProfile)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

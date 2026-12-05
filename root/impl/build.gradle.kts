plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)

            api(projects.root.api)
            implementation(projects.core.decompose)
            implementation(projects.core.ui)
            implementation(projects.core.presentation)
            implementation(projects.domain.auth)
            implementation(projects.domain.user)
            implementation(projects.featureMain.api)
            implementation(projects.featureMain.ui)
            implementation(projects.featureLogin)
            implementation(projects.featureSignup)
            implementation(projects.featureRecoverPassword)
            implementation(projects.featureBookDetails)
            implementation(projects.featureEditBook)
            implementation(projects.featureNotifications)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

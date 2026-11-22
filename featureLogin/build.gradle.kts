plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.koin.compose)

            implementation(projects.core.ui)
            implementation(projects.core.presentation)
            implementation(projects.core.utils)
            implementation(projects.domain.auth)
            implementation(projects.featureHome)
            implementation(projects.featureSignup)
            implementation(projects.featureRecoverPassword)
        }
    }
}

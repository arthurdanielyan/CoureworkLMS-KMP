plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.koin.compose)

            implementation(projects.corePresentation)
            implementation(projects.utils)
            implementation(projects.domain)
            implementation(projects.featureHome)
            implementation(projects.featureSignup)
            implementation(projects.featureRecoverPassword)
        }
    }
}

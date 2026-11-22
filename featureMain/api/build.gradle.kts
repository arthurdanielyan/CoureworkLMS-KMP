plugins {
    alias(libs.plugins.lmsKmpComposePlugin)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.decompose)
            implementation(projects.core.ui)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.coursework.lms.featureMain.api.resources"
    generateResClass = auto
}

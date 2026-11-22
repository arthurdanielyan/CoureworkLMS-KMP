rootProject.name = "LMS"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("gradlePlugins")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":composeApp")
include(":core:presentation")
include(":core:ui")
include(":core:utils")
include(":domain")
include(":data")
include(":featureLogin")
include(":featureHome")
include(":featureSearchBooks")
include(":featureBookDetails")
include(":featureEditBook")
include(":featureMyAddedBooks")
include(":featureFavorites")
include(":featureSignup")
include(":featureRecoverPassword")

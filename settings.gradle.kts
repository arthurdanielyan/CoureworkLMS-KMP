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
include(":core:decompose")
include(":core:paging")
include(":core:presentation")
include(":core:ui")
include(":core:utils")
include(":network")
include(":domain:common")
include(":domain:auth")
include(":domain:user")
include(":domain:books")
include(":domain:bookDetails")
include(":domain:reservations")
include(":domain:notifications")
include(":domain:admin")
include(":data:common")
include(":data:auth")
include(":data:user")
include(":data:books")
include(":data:bookDetails")
include(":data:reservations")
include(":data:notifications")
include(":data:admin")
include(":data:tokenStore:api")
include(":data:tokenStore:impl")
include(":root:api")
include(":root:impl")
include(":featureMain:api")
include(":featureMain:impl")
include(":featureMain:ui")
include(":featureLogin")
include(":featureSearchBooks")
include(":featureBookDetails")
include(":featureEditBook")
include(":featureMyAddedBooks")
include(":featureFavorites")
include(":featureReservations")
include(":featureNotifications")
include(":featureCirculation")
include(":featureManage")
include(":featureProfile")
include(":featureSignup")
include(":featureRecoverPassword")

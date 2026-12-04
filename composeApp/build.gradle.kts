import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.splashscreen)
            implementation(libs.koin.android)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.filekit.dialogs)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)

            implementation(projects.core.decompose)
            implementation(projects.core.ui)
            implementation(projects.core.presentation)
            implementation(projects.core.utils)
            implementation(projects.network)
            implementation(projects.data.tokenStore.impl)
            implementation(projects.data.auth)
            implementation(projects.data.user)
            implementation(projects.data.books)
            implementation(projects.data.bookDetails)
            implementation(projects.data.common)
            implementation(projects.data.reservations)
            implementation(projects.domain.reservations)
            implementation(projects.featureReservations)
            implementation(projects.data.notifications)
            implementation(projects.domain.notifications)
            implementation(projects.featureNotifications)
            implementation(projects.data.admin)
            implementation(projects.domain.admin)
            implementation(projects.featureCirculation)
            implementation(projects.featureManage)
            implementation(projects.featureProfile)
            implementation(projects.domain.auth)
            implementation(projects.domain.user)
            implementation(projects.domain.books)
            implementation(projects.domain.bookDetails)
            implementation(projects.root.api)
            implementation(projects.root.impl)
            implementation(projects.featureMain.impl)
            implementation(projects.featureLogin)
            implementation(projects.featureSearchBooks)
            implementation(projects.featureBookDetails)
            implementation(projects.featureEditBook)
            implementation(projects.featureMyAddedBooks)
            implementation(projects.featureFavorites)
            implementation(projects.featureSignup)
            implementation(projects.featureRecoverPassword)
        }
    }
}

tasks.register("packForXcode") {
    group = "build"
    dependsOn("linkDebugFrameworkIosArm64", "linkDebugFrameworkIosSimulatorArm64")

    doLast {
        val targetDir = layout.buildDirectory.dir("xcode-frameworks").get().asFile
        targetDir.mkdirs()

        copy {
            from(layout.buildDirectory.dir("bin/iosArm64/debugFramework/ComposeApp.framework"))
            into(targetDir)
        }
        copy {
            from(layout.buildDirectory.dir("bin/iosSimulatorArm64/debugFramework/ComposeApp.framework"))
            into(targetDir)
        }
    }
}

android {
    namespace = "com.coursework.lms"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.coursework.lms"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
}

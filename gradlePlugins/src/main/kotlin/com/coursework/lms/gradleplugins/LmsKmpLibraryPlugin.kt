package com.coursework.lms.gradleplugins

import com.android.build.api.dsl.androidLibrary
import org.gradle.api.Plugin
import org.gradle.api.Project

class LmsKmpLibraryPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        applyPlugins(target)
        setProjectConfig(target)
    }

    private fun applyPlugins(project: Project) {
        val libs = project.versionCatalog

        project.pluginManager.apply {
            apply(libs.getPlugin("kotlinMultiplatform"))
            apply(libs.getPlugin("androidKotlinMultiplatformLibrary"))
            apply(libs.getPlugin("androidLint"))
        }
    }

    private fun setProjectConfig(project: Project) {
        project.kotlin {
            jvmToolchain(LibraryProjectConfig.jvmToolchain)

            androidLibrary {
                namespace = project.namespaceFromPath
                compileSdk = LibraryProjectConfig.compileSdk
                minSdk = LibraryProjectConfig.minSdk
            }

            iosX64()
            iosArm64()
            iosSimulatorArm64()

            compilerOptions {
                freeCompilerArgs.add("-Xexpect-actual-classes")
            }

            sourceSets.getByName("commonMain").dependencies {
                implementation(project.versionCatalog.getLibrary("kotlin-stdlib"))
            }
        }
    }
}

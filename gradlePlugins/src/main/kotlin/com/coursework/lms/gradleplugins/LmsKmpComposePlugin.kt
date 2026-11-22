package com.coursework.lms.gradleplugins

import com.android.build.api.dsl.androidLibrary
import org.gradle.api.Plugin
import org.gradle.api.Project

class LmsKmpComposePlugin : Plugin<Project> {

    override fun apply(target: Project) {
        applyPlugins(target)
        setProjectConfig(target)
    }

    private fun applyPlugins(project: Project) {
        val libs = project.versionCatalog

        project.pluginManager.apply {
            apply(LmsKmpLibraryPlugin::class.java)
            apply(libs.getPlugin("composeCompiler"))
            apply(libs.getPlugin("composeMultiplatform"))
        }
    }

    private fun setProjectConfig(project: Project) {
        project.kotlin {
            androidLibrary {
                androidResources.enable = true
            }

            sourceSets.getByName("commonMain").dependencies {
                implementation(project.versionCatalog.getLibrary("compose-components-resources"))
            }
        }
    }
}

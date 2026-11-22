package com.coursework.lms.gradleplugins

import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal val Project.versionCatalog: VersionCatalog
    get() = extensions
        .getByType(VersionCatalogsExtension::class.java)
        .named("libs")

internal fun VersionCatalog.getPlugin(alias: String): String =
    findPlugin(alias).get().get().pluginId

internal fun VersionCatalog.getLibrary(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).get()

internal fun Project.kotlin(block: KotlinMultiplatformExtension.() -> Unit) {
    extensions.configure(KotlinMultiplatformExtension::class.java, block)
}

internal val Project.namespaceFromPath: String
    get() = (listOf(LibraryProjectConfig.namespacePrefix) + path.split(":").filter { it.isNotEmpty() })
        .joinToString(".")

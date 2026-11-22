import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.android.tools.build.gradle)
}

gradlePlugin {
    plugins {
        create("lmsKmpLibraryPlugin") {
            id = "lmsKmpLibraryPlugin"
            implementationClass = "com.coursework.lms.gradleplugins.LmsKmpLibraryPlugin"
            version = "1.0.0"
        }
        create("lmsKmpComposePlugin") {
            id = "lmsKmpComposePlugin"
            implementationClass = "com.coursework.lms.gradleplugins.LmsKmpComposePlugin"
            version = "1.0.0"
        }
    }
}

// Top-level build file. Plugins are declared here and applied in the modules.
buildscript {
    dependencies {
        // AGP 9 has built-in Kotlin support; this only bumps the bundled Kotlin Gradle Plugin
        // to the version from the catalog.
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
}

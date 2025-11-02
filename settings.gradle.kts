// File: /home/farhan/AndroidStudioProjects/VestTheCroze/settings.gradle.kts

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    // Deklarasi plugin seharusnya berada di dalam blok pluginManagement
    plugins {
        id("com.android.application") version "8.6.1"
        id("org.jetbrains.kotlin.android") version "2.0.21"
        id("androidx.room") version "2.6.1"
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io") // <-- Ini sudah benar untuk MPAndroidChart
    }
}

rootProject.name = "VestTheCroze"
include(":app")

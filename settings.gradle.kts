rootProject.name = "PametniPaketnik"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {

    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

    repositories {
        google() // Ključno za ML Kit in CameraX
        mavenCentral()
    }
}

include(":composeApp")
include("tsp-core")
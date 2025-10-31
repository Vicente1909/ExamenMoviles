

// C:/Users/titov/AndroidStudioProjects/Cafeteria/settings.gradle.kts

pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Add the repository from your build.gradle.kts here
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "MoodTracker"
include(":app")

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT) // ✅ CAMBIA A ESTO
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MyComunidad"
include(":app")
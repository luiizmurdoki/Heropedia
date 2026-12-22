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
        google()
        mavenCentral()
    }
}
rootProject.name = "Heropedia"
include(":app")
include(":core:model", ":core:data", ":core:designsystem")
include(":feature:home", ":feature:character", ":feature:arena", ":feature:collection")

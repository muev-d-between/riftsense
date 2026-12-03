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

rootProject.name = "RiftSense"

include(":app")
include(":core:model")
include(":core:engine")
include(":core:data")
include(":core:designsystem")
include(":feature:champions")
include(":feature:draft")
include(":feature:overlay")
include(":tools:fakegame")

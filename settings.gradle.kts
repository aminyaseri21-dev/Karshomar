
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

rootProject.name = "Karshomar"

include(":app")

include(":core:common")
include(":core:database")
include(":core:designsystem")
include(":core:navigation")

include(":feature:dashboard")
include(":feature:attendance")
include(":feature:calendar")
include(":feature:salary")
include(":feature:reports")
include(":feature:settings")
include(":core:domain")
include(":core:data")

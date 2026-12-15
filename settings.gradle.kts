pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "game-companion"
include(":guide")
if (file("../hero-ai-contract").isDirectory) {
    includeBuild("../hero-ai-contract")
}

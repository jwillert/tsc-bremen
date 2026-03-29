pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven {
            setUrl("https://maven.pkg.github.com/jwillert/build-logic")
            credentials {
                username = settings.providers.gradleProperty("gpr.user").orNull ?: ""
                password = settings.providers.gradleProperty("gpr.token").orNull ?: ""
            }
        }
    }
    plugins {
        kotlin("jvm") version "2.3.10"
    }
}

plugins {
    id("dev.jwillert.repositories") version "1.1.0"
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "tsc-bremen-app"

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

include("server")
include("infrastructure")

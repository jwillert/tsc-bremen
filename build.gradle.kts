plugins {
    id("io.ktor.plugin") version "3.4.1" apply false
    kotlin("plugin.serialization") version "2.3.10" apply false
    kotlin("jvm")
    id("dev.jwillert.workspace")
}

allprojects {
    group = "de.tscbremen"
    version = "1.0.0"
}

dependencies {
    implementation(kotlin("stdlib-jdk8"))
}

kotlin {
    jvmToolchain(21)
}

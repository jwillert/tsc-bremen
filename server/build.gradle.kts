import dev.jwillert.gradle.docker.PushDockerImageTask
import dev.jwillert.gradle.flyway.BuildFlywayImageTask

val postgresql_driver_version: String by project
val exposed_version: String by project

plugins {
    kotlin("jvm")
    id("io.ktor.plugin")
    id("dev.jwillert.daisyui") version "0.1.0"
    kotlin("plugin.serialization")
    id("dev.jwillert.helm")
    id("io.kotest") version "6.1.7"
}

daisyui {
    scanPaths.set(
        listOf(
            "src/main/kotlin",
            "src/main/resources"
        )
    )
    themes.set(listOf("light", "corporate", "dark"))
    minify.set(true)
}

val flywayRuntime by configurations.creating

dependencies {
    implementation(kotlin("stdlib-jdk8"))
    implementation("io.ktor:ktor-server-core-jvm")
    implementation("io.ktor:ktor-server-netty-jvm")
    implementation("io.ktor:ktor-server-html-builder-jvm")
    implementation("io.ktor:ktor-server-status-pages-jvm")
    implementation("io.ktor:ktor-server-core")
    implementation("io.ktor:ktor-server-html-builder")
    implementation("io.ktor:ktor-server-auth")

    implementation("io.ktor:ktor-htmx")
    implementation("io.ktor:ktor-htmx-html")
    implementation("io.ktor:ktor-server-htmx")

    implementation("io.ktor:ktor-server-sessions")
    implementation("io.ktor:ktor-server-rate-limit")

    implementation("io.insert-koin:koin-ktor:3.5.3")
    implementation("io.insert-koin:koin-logger-slf4j:3.5.3")

    implementation("io.ktor:ktor-client-core")
    implementation("io.ktor:ktor-client-cio")
    implementation("io.ktor:ktor-client-content-negotiation")
    implementation("io.ktor:ktor-serialization-kotlinx-json")

    implementation("dev.jwillert:ktor-ddd:0.2.0")
    implementation("dev.jwillert:ktor-ddd-exposed:0.2.0")

    implementation("ch.qos.logback:logback-classic:1.4.14")

    implementation("org.postgresql:postgresql:${postgresql_driver_version}")
    implementation("org.jetbrains.exposed:exposed-core:${exposed_version}")
    implementation("org.jetbrains.exposed:exposed-dao:${exposed_version}")
    implementation("org.jetbrains.exposed:exposed-kotlin-datetime:${exposed_version}")
    implementation("org.jetbrains.exposed:exposed-jdbc:${exposed_version}")
    implementation("org.jetbrains.exposed:exposed-migration-core:${exposed_version}")
    implementation("org.jetbrains.exposed:exposed-migration-jdbc:${exposed_version}")

    implementation("org.jetbrains.kotlinx:kotlinx-html:0.12.0")

    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter-api:5.13.4")
    testImplementation("org.junit.jupiter:junit-jupiter-params:5.13.4")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.13.4")
    testImplementation("io.mockk:mockk:1.14.9")

    testImplementation("io.kotest:kotest-assertions-core:6.1.7")
    testImplementation("io.kotest:kotest-runner-junit5:6.1.7")
    testImplementation("io.ktor:ktor-server-test-host")

    flywayRuntime("org.flywaydb:flyway-commandline:12.0.3")
    flywayRuntime("org.postgresql:postgresql:$postgresql_driver_version")
}

application {
    mainClass.set("de.tscbremen.dergeraet.ApplicationKt")
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<JavaExec>("runDev") {
    group = "application"
    mainClass.set("de.tscbremen.dergeraet.ApplicationKt")
    classpath = sourceSets["main"].runtimeClasspath
    systemProperty("io.ktor.development", "true")
}

java {
    targetCompatibility = JavaVersion.VERSION_21
    sourceCompatibility = JavaVersion.VERSION_21
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

kotlin {
    jvmToolchain(21)
}

ktor {
    docker {
        jreVersion.set(JavaVersion.VERSION_21)
        localImageName.set("server")

        externalRegistry.set(
            io.ktor.plugin.features.DockerImageRegistry.externalRegistry(
                username = providers.environmentVariable("GITHUB_ACTOR"),
                password = providers.environmentVariable("GITHUB_TOKEN"),
                project = provider { "tsc-bremen/server" },
                namespace = provider { "jwillert" },
                hostname = provider { "ghcr.io" }
            )
        )
    }
}

tasks.register<JavaExec>("flywayMigrate") {
    classpath = flywayRuntime
    mainClass.set("org.flywaydb.commandline.Main")
    args(
        "migrate",
        "-url=jdbc:postgresql://localhost:5432/tsc_bremen?sslmode=disable",
        "-user=tsc_bremen",
        "-password=tsc_bremen_pw",
        "-locations=filesystem:migrations"
    )
}

val flywayImageName = "ghcr.io/jwillert/tsc-bremen/server-flyway:latest"

tasks.register<BuildFlywayImageTask>("buildFlywayImage") {
    imageName.set(flywayImageName)
    dockerBinary = "podman"
}

tasks.register<PushDockerImageTask>("pushFlywayImage") {
    group = "flyway"
    dockerBinary = "podman"
    dependsOn("buildFlywayImage")
    imageName.set(flywayImageName)
}

jib {
    container {
        mainClass = "de.tscbremen.dergeraet.ApplicationKt"
    }
}

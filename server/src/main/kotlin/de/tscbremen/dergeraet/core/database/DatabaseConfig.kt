package de.tscbremen.dergeraet.core.database

import io.ktor.server.config.*

data class DatabaseConfig(
    val url: String,
    val user: String,
    val password: String,
    val driver: String,
    val maxPoolSize: Int
)

fun ApplicationConfig.getDatabaseConfig(): DatabaseConfig {
    return DatabaseConfig(
        url = property("database.url").getString(),
        user = property("database.user").getString(),
        password = property("database.password").getString(),
        driver = property("database.driver").getString(),
        maxPoolSize = property("database.maxPoolSize").getString().toInt()
    )
}

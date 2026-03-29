package de.tscbremen.dergeraet.core.infra.database

import org.jetbrains.exposed.v1.jdbc.Database

object DatabaseFactory {
    fun init(
        url: String,
        driver: String,
        user: String,
        password: String
    ): Database {
        return Database.connect(
            url = url,
            driver = driver,
            user = user,
            password = password
        )
    }
}

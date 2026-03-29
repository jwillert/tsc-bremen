package de.tscbremen.dergeraet

import de.tscbremen.dergeraet.core.database.getDatabaseConfig
import de.tscbremen.dergeraet.core.infra.database.DatabaseFactory
import de.tscbremen.dergeraet.core.plugins.configureRouting
import de.tscbremen.dergeraet.fillingstation.infra.di.fillingStationModule
import io.ktor.server.application.*
import io.ktor.server.netty.*
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun main(args: Array<String>) = EngineMain.main(args)

fun Application.module() {
    val dbConfig = environment.config.getDatabaseConfig()
    DatabaseFactory.init(
        url = dbConfig.url,
        driver = dbConfig.driver,
        user = dbConfig.user,
        password = dbConfig.password
    )

    install(Koin) {
        slf4jLogger()
        modules(fillingStationModule)
    }

    configureRouting()
}

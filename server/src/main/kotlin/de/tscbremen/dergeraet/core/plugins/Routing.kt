package de.tscbremen.dergeraet.core.plugins

import de.tscbremen.dergeraet.fillingstation.infra.adapter.input.web.routes.configureFillingStationRoutes
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        staticResources("/static", "static")

        configureFillingStationRoutes()

        get("/health") {
            call.respondText("OK", status = HttpStatusCode.OK)
        }
    }
}

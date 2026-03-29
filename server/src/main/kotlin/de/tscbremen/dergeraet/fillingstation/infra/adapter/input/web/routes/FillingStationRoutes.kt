package de.tscbremen.dergeraet.fillingstation.infra.adapter.input.web.routes

import de.tscbremen.dergeraet.fillingstation.application.service.FillingStationService
import de.tscbremen.dergeraet.fillingstation.domain.FillingStationTankSection
import de.tscbremen.dergeraet.fillingstation.domain.toFillingStationTankSection
import de.tscbremen.dergeraet.fillingstation.infra.adapter.input.web.components.*
import io.ktor.server.html.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import kotlinx.html.*
import org.koin.ktor.ext.get

fun Route.configureFillingStationRoutes() {
    val service = this.application.get<FillingStationService>()

    get("/") {
        val station = service.getFillingStation()
        call.respondHtml {
            dashboardPage {
                h1(classes = "text-2xl font-semibold mb-6") { +"Status leerer DTGs" }
                div(classes = "grid grid-cols-3 gap-4") {
                    for (section in FillingStationTankSection.entries) {
                        tankSectionCard(section, station.countForSection(section).value)
                    }
                    pressureCard(station.storageTankPressure.value)
                }
            }
        }
    }

    post("/filling-station/{section}/increment") {
        val sectionParam = call.parameters["section"] ?: error("Missing section")
        val section = sectionParam.toFillingStationTankSection()
        val station = service.increment(section)
        call.respondHtml {
            body {
                tankCounter(section, station.countForSection(section).value)
            }
        }
    }

    post("/filling-station/{section}/decrement") {
        val sectionParam = call.parameters["section"] ?: error("Missing section")
        val section = sectionParam.toFillingStationTankSection()
        val station = service.decrement(section)
        call.respondHtml {
            body {
                tankCounter(section, station.countForSection(section).value)
            }
        }
    }

    post("/filling-station/pressure") {
        val params = call.receiveParameters()
        val pressure = params["pressure"]?.toIntOrNull() ?: 0
        val station = service.updatePressure(pressure)
        call.respondHtml {
            body {
                pressureWidget(station.storageTankPressure.value)
            }
        }
    }
}

package de.tscbremen.dergeraet.fillingstation.infra.adapter.input.web.routes

import de.tscbremen.dergeraet.core.plugins.configureRouting
import de.tscbremen.dergeraet.fillingstation.application.service.FillingStationService
import de.tscbremen.dergeraet.fillingstation.domain.*
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import io.mockk.*
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin

class FillingStationRoutesTest : DescribeSpec({

    val mockService = mockk<FillingStationService>()

    fun ApplicationTestBuilder.setup() {
        install(Koin) { modules(module { single { mockService } }) }
        application {
            configureRouting()
        }
    }

    beforeEach { clearMocks(mockService) }
    afterEach { stopKoin() }

    describe("GET /health") {
        it("returns 200 OK") {
            testApplication {
                setup()
                client.get("/health").status shouldBe HttpStatusCode.OK
            }
        }
    }

    describe("GET /") {
        it("returns 200 with all three section labels") {
            coEvery { mockService.getFillingStation() } returns FillingStation.createNew()

            testApplication {
                setup()
                val body = client.get("/").bodyAsText()
                body shouldContain "Vorraum"
                body shouldContain "Kompressorraum"
                body shouldContain "Kompressor"
            }
        }

        it("displays the current pressure value") {
            val station = FillingStation(
                FillingStationId(FillingStation.DEFAULT_ID),
                TankCount(0), TankCount(0), TankCount(0), TankPressure(180),
            )
            coEvery { mockService.getFillingStation() } returns station

            testApplication {
                setup()
                client.get("/").bodyAsText() shouldContain "180 bar"
            }
        }
    }

    describe("POST /filling-station/{section}/increment") {
        it("increments FOYER and returns the updated counter HTML") {
            val station = FillingStation(
                FillingStationId(FillingStation.DEFAULT_ID),
                TankCount(1), TankCount(0), TankCount(0), TankPressure(0),
            )
            coEvery { mockService.increment(FillingStationTankSection.FOYER) } returns station

            testApplication {
                setup()
                val response = client.post("/filling-station/foyer/increment")
                response.status shouldBe HttpStatusCode.OK
                response.bodyAsText() shouldContain "counter-foyer"
            }
        }

        it("increments COMPRESSOR_ROOM and returns the updated counter HTML") {
            val station = FillingStation(
                FillingStationId(FillingStation.DEFAULT_ID),
                TankCount(0), TankCount(3), TankCount(0), TankPressure(0),
            )
            coEvery { mockService.increment(FillingStationTankSection.COMPRESSOR_ROOM) } returns station

            testApplication {
                setup()
                val response = client.post("/filling-station/compressor_room/increment")
                response.status shouldBe HttpStatusCode.OK
                response.bodyAsText() shouldContain "counter-compressor_room"
            }
        }

        it("increments COMPRESSOR and returns the updated counter HTML") {
            val station = FillingStation.createNew()
            coEvery { mockService.increment(FillingStationTankSection.COMPRESSOR) } returns station

            testApplication {
                setup()
                val response = client.post("/filling-station/compressor/increment")
                response.status shouldBe HttpStatusCode.OK
                response.bodyAsText() shouldContain "counter-compressor"
            }
        }
    }

    describe("POST /filling-station/{section}/decrement") {
        it("decrements FOYER and returns the updated counter HTML") {
            val station = FillingStation(
                FillingStationId(FillingStation.DEFAULT_ID),
                TankCount(2), TankCount(0), TankCount(0), TankPressure(0),
            )
            coEvery { mockService.decrement(FillingStationTankSection.FOYER) } returns station

            testApplication {
                setup()
                val response = client.post("/filling-station/foyer/decrement")
                response.status shouldBe HttpStatusCode.OK
                response.bodyAsText() shouldContain "counter-foyer"
            }
        }

        it("decrements COMPRESSOR_ROOM and returns the updated counter HTML") {
            val station = FillingStation.createNew()
            coEvery { mockService.decrement(FillingStationTankSection.COMPRESSOR_ROOM) } returns station

            testApplication {
                setup()
                val response = client.post("/filling-station/compressor_room/decrement")
                response.status shouldBe HttpStatusCode.OK
            }
        }

        it("decrements COMPRESSOR and returns the updated counter HTML") {
            val station = FillingStation.createNew()
            coEvery { mockService.decrement(FillingStationTankSection.COMPRESSOR) } returns station

            testApplication {
                setup()
                val response = client.post("/filling-station/compressor/decrement")
                response.status shouldBe HttpStatusCode.OK
            }
        }
    }

    describe("POST /filling-station/pressure") {
        it("updates pressure and returns pressure widget with new value") {
            val station = FillingStation(
                FillingStationId(FillingStation.DEFAULT_ID),
                TankCount(0), TankCount(0), TankCount(0), TankPressure(150),
            )
            coEvery { mockService.updatePressure(150) } returns station

            testApplication {
                setup()
                val response = client.post("/filling-station/pressure") {
                    contentType(ContentType.Application.FormUrlEncoded)
                    setBody("pressure=150")
                }
                response.status shouldBe HttpStatusCode.OK
                response.bodyAsText() shouldContain "150 bar"
            }
        }

        it("defaults to 0 when pressure param is absent") {
            val station = FillingStation.createNew()
            coEvery { mockService.updatePressure(0) } returns station

            testApplication {
                setup()
                val response = client.post("/filling-station/pressure") {
                    contentType(ContentType.Application.FormUrlEncoded)
                }
                response.status shouldBe HttpStatusCode.OK
            }
        }
    }
})

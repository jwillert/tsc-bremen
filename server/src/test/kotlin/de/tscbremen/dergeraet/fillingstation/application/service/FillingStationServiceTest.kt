package de.tscbremen.dergeraet.fillingstation.application.service

import de.tscbremen.dergeraet.fillingstation.application.port.FillingStationRepository
import de.tscbremen.dergeraet.fillingstation.domain.*
import dev.jwillert.ddd.UnitOfWork
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.mockk.*

class FillingStationServiceTest : DescribeSpec({

    val repository = mockk<FillingStationRepository>()
    val uow = object : UnitOfWork {
        override suspend fun <T> invoke(block: suspend () -> T): T = block()
    }
    val service = FillingStationService(repository, uow)

    beforeEach { clearMocks(repository) }

    describe("getFillingStation") {
        it("returns the station from the repository") {
            val station = FillingStation.createNew()
            every { repository.find() } returns station

            service.getFillingStation() shouldBe station
            verify(exactly = 1) { repository.find() }
        }
    }

    describe("increment") {
        it("increments FOYER, saves, and returns updated station") {
            val station = FillingStation.createNew()
            every { repository.find() } returns station
            every { repository.save(station) } just Runs

            val result = service.increment(FillingStationTankSection.FOYER)

            result.foyerTankCount shouldBe TankCount(1)
            verify(exactly = 1) { repository.save(station) }
        }

        it("increments COMPRESSOR_ROOM, saves, and returns updated station") {
            val station = FillingStation.createNew()
            every { repository.find() } returns station
            every { repository.save(station) } just Runs

            val result = service.increment(FillingStationTankSection.COMPRESSOR_ROOM)

            result.compressorRoomTankCount shouldBe TankCount(1)
            verify(exactly = 1) { repository.save(station) }
        }

        it("increments COMPRESSOR, saves, and returns updated station") {
            val station = FillingStation.createNew()
            every { repository.find() } returns station
            every { repository.save(station) } just Runs

            val result = service.increment(FillingStationTankSection.COMPRESSOR)

            result.compressorTankCount shouldBe TankCount(1)
            verify(exactly = 1) { repository.save(station) }
        }

        it("does not save when domain rule is violated") {
            val station = FillingStation(
                FillingStationId(FillingStation.DEFAULT_ID),
                TankCount(10), TankCount(0), TankCount(0), TankPressure(0),
            )
            every { repository.find() } returns station

            shouldThrow<IllegalStateException> { service.increment(FillingStationTankSection.FOYER) }
            verify(exactly = 0) { repository.save(any()) }
        }
    }

    describe("decrement") {
        it("decrements FOYER, saves, and returns updated station") {
            val station = FillingStation(
                FillingStationId(FillingStation.DEFAULT_ID),
                TankCount(3), TankCount(0), TankCount(0), TankPressure(0),
            )
            every { repository.find() } returns station
            every { repository.save(station) } just Runs

            val result = service.decrement(FillingStationTankSection.FOYER)

            result.foyerTankCount shouldBe TankCount(2)
            verify(exactly = 1) { repository.save(station) }
        }

        it("decrements COMPRESSOR_ROOM, saves, and returns updated station") {
            val station = FillingStation(
                FillingStationId(FillingStation.DEFAULT_ID),
                TankCount(0), TankCount(5), TankCount(0), TankPressure(0),
            )
            every { repository.find() } returns station
            every { repository.save(station) } just Runs

            val result = service.decrement(FillingStationTankSection.COMPRESSOR_ROOM)

            result.compressorRoomTankCount shouldBe TankCount(4)
        }

        it("decrements COMPRESSOR, saves, and returns updated station") {
            val station = FillingStation(
                FillingStationId(FillingStation.DEFAULT_ID),
                TankCount(0), TankCount(0), TankCount(7), TankPressure(0),
            )
            every { repository.find() } returns station
            every { repository.save(station) } just Runs

            val result = service.decrement(FillingStationTankSection.COMPRESSOR)

            result.compressorTankCount shouldBe TankCount(6)
        }

        it("does not save when domain rule is violated") {
            val station = FillingStation.createNew()
            every { repository.find() } returns station

            shouldThrow<IllegalStateException> { service.decrement(FillingStationTankSection.FOYER) }
            verify(exactly = 0) { repository.save(any()) }
        }
    }

    describe("updatePressure") {
        it("updates pressure, saves, and returns updated station") {
            val station = FillingStation.createNew()
            every { repository.find() } returns station
            every { repository.save(station) } just Runs

            val result = service.updatePressure(250)

            result.storageTankPressure shouldBe TankPressure(250)
            verify(exactly = 1) { repository.save(station) }
        }

        it("can set pressure to 0") {
            val station = FillingStation(
                FillingStationId(FillingStation.DEFAULT_ID),
                TankCount(0), TankCount(0), TankCount(0), TankPressure(200),
            )
            every { repository.find() } returns station
            every { repository.save(station) } just Runs

            val result = service.updatePressure(0)

            result.storageTankPressure shouldBe TankPressure(0)
        }
    }
})

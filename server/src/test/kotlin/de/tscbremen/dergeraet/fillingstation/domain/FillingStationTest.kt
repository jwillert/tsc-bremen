package de.tscbremen.dergeraet.fillingstation.domain

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe

class FillingStationTest : DescribeSpec({

    describe("FillingStation") {

        describe("createNew") {
            it("creates station with all counts and pressure at zero") {
                val station = FillingStation.createNew()

                station.id shouldBe FillingStationId(FillingStation.DEFAULT_ID)
                station.foyerTankCount shouldBe TankCount(0)
                station.compressorRoomTankCount shouldBe TankCount(0)
                station.compressorTankCount shouldBe TankCount(0)
                station.storageTankPressure shouldBe TankPressure(0)
            }
        }

        describe("incrementTank") {

            context("FOYER") {
                it("increments foyer count by 1") {
                    val station = FillingStation.createNew()
                    station.incrementTank(FillingStationTankSection.FOYER)
                    station.foyerTankCount shouldBe TankCount(1)
                }

                it("does not affect other sections") {
                    val station = FillingStation.createNew()
                    station.incrementTank(FillingStationTankSection.FOYER)
                    station.compressorRoomTankCount shouldBe TankCount(0)
                    station.compressorTankCount shouldBe TankCount(0)
                }

                it("throws when exceeding max capacity of 10") {
                    val station = stationWithCounts(foyerCount = 10)
                    shouldThrow<IllegalStateException> {
                        station.incrementTank(FillingStationTankSection.FOYER)
                    }
                }

                it("allows increment up to max capacity") {
                    val station = stationWithCounts(foyerCount = 9)
                    station.incrementTank(FillingStationTankSection.FOYER)
                    station.foyerTankCount shouldBe TankCount(10)
                }
            }

            context("COMPRESSOR_ROOM") {
                it("increments compressor room count by 1") {
                    val station = FillingStation.createNew()
                    station.incrementTank(FillingStationTankSection.COMPRESSOR_ROOM)
                    station.compressorRoomTankCount shouldBe TankCount(1)
                }

                it("throws when exceeding max capacity of 10") {
                    val station = stationWithCounts(compressorRoomCount = 10)
                    shouldThrow<IllegalStateException> {
                        station.incrementTank(FillingStationTankSection.COMPRESSOR_ROOM)
                    }
                }
            }

            context("COMPRESSOR") {
                it("increments compressor count by 1") {
                    val station = FillingStation.createNew()
                    station.incrementTank(FillingStationTankSection.COMPRESSOR)
                    station.compressorTankCount shouldBe TankCount(1)
                }

                it("throws when exceeding max capacity of 10") {
                    val station = stationWithCounts(compressorCount = 10)
                    shouldThrow<IllegalStateException> {
                        station.incrementTank(FillingStationTankSection.COMPRESSOR)
                    }
                }
            }
        }

        describe("decrementTank") {

            context("FOYER") {
                it("decrements foyer count by 1") {
                    val station = stationWithCounts(foyerCount = 3)
                    station.decrementTank(FillingStationTankSection.FOYER)
                    station.foyerTankCount shouldBe TankCount(2)
                }

                it("throws when decrementing below 0") {
                    val station = FillingStation.createNew()
                    shouldThrow<IllegalStateException> {
                        station.decrementTank(FillingStationTankSection.FOYER)
                    }
                }

                it("allows decrement to 0") {
                    val station = stationWithCounts(foyerCount = 1)
                    station.decrementTank(FillingStationTankSection.FOYER)
                    station.foyerTankCount shouldBe TankCount(0)
                }
            }

            context("COMPRESSOR_ROOM") {
                it("decrements compressor room count by 1") {
                    val station = stationWithCounts(compressorRoomCount = 5)
                    station.decrementTank(FillingStationTankSection.COMPRESSOR_ROOM)
                    station.compressorRoomTankCount shouldBe TankCount(4)
                }

                it("throws when decrementing below 0") {
                    val station = FillingStation.createNew()
                    shouldThrow<IllegalStateException> {
                        station.decrementTank(FillingStationTankSection.COMPRESSOR_ROOM)
                    }
                }
            }

            context("COMPRESSOR") {
                it("decrements compressor count by 1") {
                    val station = stationWithCounts(compressorCount = 7)
                    station.decrementTank(FillingStationTankSection.COMPRESSOR)
                    station.compressorTankCount shouldBe TankCount(6)
                }

                it("throws when decrementing below 0") {
                    val station = FillingStation.createNew()
                    shouldThrow<IllegalStateException> {
                        station.decrementTank(FillingStationTankSection.COMPRESSOR)
                    }
                }
            }
        }

        describe("countForSection") {
            it("returns foyer count for FOYER") {
                val station = stationWithCounts(foyerCount = 3)
                station.countForSection(FillingStationTankSection.FOYER) shouldBe TankCount(3)
            }

            it("returns compressor room count for COMPRESSOR_ROOM") {
                val station = stationWithCounts(compressorRoomCount = 5)
                station.countForSection(FillingStationTankSection.COMPRESSOR_ROOM) shouldBe TankCount(5)
            }

            it("returns compressor count for COMPRESSOR") {
                val station = stationWithCounts(compressorCount = 8)
                station.countForSection(FillingStationTankSection.COMPRESSOR) shouldBe TankCount(8)
            }
        }

        describe("updatePressure") {
            it("updates the storage tank pressure") {
                val station = FillingStation.createNew()
                station.updatePressure(TankPressure(250))
                station.storageTankPressure shouldBe TankPressure(250)
            }

            it("can reset pressure to 0") {
                val station = stationWithCounts(pressure = 200)
                station.updatePressure(TankPressure(0))
                station.storageTankPressure shouldBe TankPressure(0)
            }

            it("does not affect tank counts") {
                val station = stationWithCounts(foyerCount = 3, compressorRoomCount = 2, compressorCount = 1)
                station.updatePressure(TankPressure(150))
                station.foyerTankCount shouldBe TankCount(3)
                station.compressorRoomTankCount shouldBe TankCount(2)
                station.compressorTankCount shouldBe TankCount(1)
            }
        }
    }
})

private fun stationWithCounts(
    foyerCount: Int = 0,
    compressorRoomCount: Int = 0,
    compressorCount: Int = 0,
    pressure: Int = 0,
) = FillingStation(
    FillingStationId(FillingStation.DEFAULT_ID),
    TankCount(foyerCount),
    TankCount(compressorRoomCount),
    TankCount(compressorCount),
    TankPressure(pressure),
)

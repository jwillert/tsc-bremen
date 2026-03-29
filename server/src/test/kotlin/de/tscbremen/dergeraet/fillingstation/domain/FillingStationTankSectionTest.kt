package de.tscbremen.dergeraet.fillingstation.domain

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe

class FillingStationTankSectionTest : DescribeSpec({

    describe("FillingStationTankSection") {

        describe("label") {
            it("FOYER returns German label 'Vorraum'") {
                FillingStationTankSection.FOYER.label() shouldBe "Vorraum"
            }

            it("COMPRESSOR_ROOM returns German label 'Kompressorraum'") {
                FillingStationTankSection.COMPRESSOR_ROOM.label() shouldBe "Kompressorraum"
            }

            it("COMPRESSOR returns German label 'Kompressor'") {
                FillingStationTankSection.COMPRESSOR.label() shouldBe "Kompressor"
            }
        }
    }

    describe("toFillingStationTankSection") {
        it("parses lowercase 'foyer' to FOYER") {
            "foyer".toFillingStationTankSection() shouldBe FillingStationTankSection.FOYER
        }

        it("parses uppercase 'FOYER' to FOYER") {
            "FOYER".toFillingStationTankSection() shouldBe FillingStationTankSection.FOYER
        }

        it("parses mixed case 'Foyer' to FOYER") {
            "Foyer".toFillingStationTankSection() shouldBe FillingStationTankSection.FOYER
        }

        it("parses 'compressor_room' to COMPRESSOR_ROOM") {
            "compressor_room".toFillingStationTankSection() shouldBe FillingStationTankSection.COMPRESSOR_ROOM
        }

        it("parses 'compressor' to COMPRESSOR") {
            "compressor".toFillingStationTankSection() shouldBe FillingStationTankSection.COMPRESSOR
        }

        it("throws for an unknown section name") {
            shouldThrow<IllegalArgumentException> {
                "unknown".toFillingStationTankSection()
            }
        }

        it("throws for an empty string") {
            shouldThrow<IllegalArgumentException> {
                "".toFillingStationTankSection()
            }
        }
    }
})

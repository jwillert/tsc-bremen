package de.tscbremen.dergeraet.fillingstation.infra.adapter.input.web.components

import de.tscbremen.dergeraet.fillingstation.domain.FillingStationTankSection
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.string.shouldContain
import kotlinx.html.div
import kotlinx.html.stream.createHTML

class TankSectionCardTest : DescribeSpec({

    describe("tankSectionCard") {

        describe("section label") {
            it("shows German label 'Vorraum' for FOYER") {
                val html = renderTankSectionCard(FillingStationTankSection.FOYER, 0)
                html shouldContain "Vorraum"
            }

            it("shows German label 'Kompressorraum' for COMPRESSOR_ROOM") {
                val html = renderTankSectionCard(FillingStationTankSection.COMPRESSOR_ROOM, 0)
                html shouldContain "Kompressorraum"
            }

            it("shows German label 'Kompressor' for COMPRESSOR") {
                val html = renderTankSectionCard(FillingStationTankSection.COMPRESSOR, 0)
                html shouldContain "Kompressor"
            }
        }

        describe("count display") {
            it("displays count 0") {
                val html = renderTankSectionCard(FillingStationTankSection.FOYER, 0)
                html shouldContain ">0<"
            }

            it("displays count 5") {
                val html = renderTankSectionCard(FillingStationTankSection.FOYER, 5)
                html shouldContain ">5<"
            }

            it("displays count 10") {
                val html = renderTankSectionCard(FillingStationTankSection.FOYER, 10)
                html shouldContain ">10<"
            }
        }

        describe("card structure") {
            it("renders as a card") {
                val html = renderTankSectionCard(FillingStationTankSection.FOYER, 0)
                html shouldContain "card"
            }
        }
    }

    describe("tankCounter") {

        describe("counter id") {
            it("uses lowercase section name as id for FOYER") {
                val html = renderTankCounter(FillingStationTankSection.FOYER, 0)
                html shouldContain "id=\"counter-foyer\""
            }

            it("uses lowercase section name as id for COMPRESSOR_ROOM") {
                val html = renderTankCounter(FillingStationTankSection.COMPRESSOR_ROOM, 0)
                html shouldContain "id=\"counter-compressor_room\""
            }

            it("uses lowercase section name as id for COMPRESSOR") {
                val html = renderTankCounter(FillingStationTankSection.COMPRESSOR, 0)
                html shouldContain "id=\"counter-compressor\""
            }
        }

        describe("HTMX increment") {
            it("posts to the correct increment endpoint for FOYER") {
                val html = renderTankCounter(FillingStationTankSection.FOYER, 0)
                html shouldContain "hx-post=\"/filling-station/foyer/increment\""
            }

            it("posts to the correct increment endpoint for COMPRESSOR_ROOM") {
                val html = renderTankCounter(FillingStationTankSection.COMPRESSOR_ROOM, 0)
                html shouldContain "hx-post=\"/filling-station/compressor_room/increment\""
            }

            it("posts to the correct increment endpoint for COMPRESSOR") {
                val html = renderTankCounter(FillingStationTankSection.COMPRESSOR, 0)
                html shouldContain "hx-post=\"/filling-station/compressor/increment\""
            }

            it("targets own counter div for replacement") {
                val html = renderTankCounter(FillingStationTankSection.FOYER, 0)
                html shouldContain "hx-target=\"#counter-foyer\""
            }

            it("swaps the outer HTML") {
                val html = renderTankCounter(FillingStationTankSection.FOYER, 0)
                html shouldContain "hx-swap=\"outerHTML\""
            }
        }

        describe("HTMX decrement") {
            it("posts to the correct decrement endpoint for FOYER") {
                val html = renderTankCounter(FillingStationTankSection.FOYER, 0)
                html shouldContain "hx-post=\"/filling-station/foyer/decrement\""
            }

            it("posts to the correct decrement endpoint for COMPRESSOR_ROOM") {
                val html = renderTankCounter(FillingStationTankSection.COMPRESSOR_ROOM, 0)
                html shouldContain "hx-post=\"/filling-station/compressor_room/decrement\""
            }

            it("posts to the correct decrement endpoint for COMPRESSOR") {
                val html = renderTankCounter(FillingStationTankSection.COMPRESSOR, 0)
                html shouldContain "hx-post=\"/filling-station/compressor/decrement\""
            }
        }

        describe("SVG icons") {
            it("renders a plus icon for the increment button") {
                val html = renderTankCounter(FillingStationTankSection.FOYER, 0)
                html shouldContain "M12 4.5v15m7.5-7.5h-15"
            }

            it("renders a minus icon for the decrement button") {
                val html = renderTankCounter(FillingStationTankSection.FOYER, 0)
                html shouldContain "M5 12h14"
            }
        }
    }

    describe("IconSvgs") {
        it("plus svg contains the plus path") {
            IconSvgs.plus() shouldContain "M12 4.5v15m7.5-7.5h-15"
        }

        it("minus svg contains the minus path") {
            IconSvgs.minus() shouldContain "M5 12h14"
        }

        it("plus svg uses the given class") {
            IconSvgs.plus("custom-class") shouldContain "class=\"custom-class\""
        }

        it("minus svg uses the given class") {
            IconSvgs.minus("custom-class") shouldContain "class=\"custom-class\""
        }
    }
})

private fun renderTankSectionCard(section: FillingStationTankSection, count: Int): String =
    createHTML().div {
        tankSectionCard(section, count)
    }

private fun renderTankCounter(section: FillingStationTankSection, count: Int): String =
    createHTML().div {
        tankCounter(section, count)
    }

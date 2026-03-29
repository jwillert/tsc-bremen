package de.tscbremen.dergeraet.fillingstation.infra.adapter.input.web.components

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlinx.html.div
import kotlinx.html.stream.createHTML

class PressureCardTest : DescribeSpec({

    describe("pressureWidget") {

        describe("pressure display") {
            it("shows the pressure value in bar") {
                val html = renderPressureWidget(150)
                html shouldContain "150 bar"
            }

            it("shows 0 bar at minimum") {
                val html = renderPressureWidget(0)
                html shouldContain "0 bar"
            }

            it("shows 300 bar at maximum") {
                val html = renderPressureWidget(300)
                html shouldContain "300 bar"
            }
        }

        describe("color coding") {
            context("pressure below 100 (critical)") {
                it("uses error text color") {
                    val html = renderPressureWidget(0)
                    html shouldContain "text-error"
                }

                it("uses error background for progress bar") {
                    val html = renderPressureWidget(0)
                    html shouldContain "bg-error"
                }

                it("applies error color at pressure 99") {
                    val html = renderPressureWidget(99)
                    html shouldContain "text-error"
                }
            }

            context("pressure between 100 and 199 (warning)") {
                it("uses warning text color at 100") {
                    val html = renderPressureWidget(100)
                    html shouldContain "text-warning"
                    html shouldNotContain "text-error"
                }

                it("uses warning background for progress bar") {
                    val html = renderPressureWidget(100)
                    html shouldContain "bg-warning"
                }

                it("applies warning color at pressure 199") {
                    val html = renderPressureWidget(199)
                    html shouldContain "text-warning"
                }
            }

            context("pressure 200 and above (ok)") {
                it("uses success text color at 200") {
                    val html = renderPressureWidget(200)
                    html shouldContain "text-success"
                    html shouldNotContain "text-warning"
                    html shouldNotContain "text-error"
                }

                it("uses success background for progress bar") {
                    val html = renderPressureWidget(200)
                    html shouldContain "bg-success"
                }

                it("applies success color at max pressure 300") {
                    val html = renderPressureWidget(300)
                    html shouldContain "text-success"
                }
            }
        }

        describe("progress bar width") {
            it("is 0% at pressure 0") {
                val html = renderPressureWidget(0)
                html shouldContain "width: 0%"
            }

            it("is 100% at pressure 300") {
                val html = renderPressureWidget(300)
                html shouldContain "width: 100%"
            }

            it("is 50% at pressure 150") {
                val html = renderPressureWidget(150)
                html shouldContain "width: 50%"
            }

            it("is 33% at pressure 100") {
                val html = renderPressureWidget(100)
                html shouldContain "width: 33%"
            }
        }

        describe("slider input") {
            it("has the correct range bounds") {
                val html = renderPressureWidget(150)
                html shouldContain "min=\"0\""
                html shouldContain "max=\"300\""
            }

            it("reflects the current pressure as slider value") {
                val html = renderPressureWidget(150)
                html shouldContain "value=\"150\""
            }

            it("has step of 5") {
                val html = renderPressureWidget(150)
                html shouldContain "step=\"5\""
            }
        }

        describe("HTMX integration") {
            it("posts to the pressure endpoint on change") {
                val html = renderPressureWidget(100)
                html shouldContain "hx-post=\"/filling-station/pressure\""
            }

            it("targets the pressure widget for replacement") {
                val html = renderPressureWidget(100)
                html shouldContain "hx-target=\"#pressure-widget\""
            }

            it("swaps the outer HTML") {
                val html = renderPressureWidget(100)
                html shouldContain "hx-swap=\"outerHTML\""
            }
        }

        describe("widget id") {
            it("has id 'pressure-widget' on the root element") {
                val html = renderPressureWidget(100)
                html shouldContain "id=\"pressure-widget\""
            }
        }
    }

    describe("pressureCard") {
        it("wraps the widget in a card with title 'Speicherflasche'") {
            val html = renderPressureCard(150)
            html shouldContain "Speicherflasche"
            html shouldContain "card"
        }

        it("spans 3 columns") {
            val html = renderPressureCard(150)
            html shouldContain "col-span-3"
        }
    }
})

private fun renderPressureWidget(pressure: Int): String =
    createHTML().div {
        pressureWidget(pressure)
    }

private fun renderPressureCard(pressure: Int): String =
    createHTML().div {
        pressureCard(pressure)
    }

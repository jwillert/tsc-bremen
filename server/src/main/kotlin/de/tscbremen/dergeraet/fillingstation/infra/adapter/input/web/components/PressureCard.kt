package de.tscbremen.dergeraet.fillingstation.infra.adapter.input.web.components

import kotlinx.html.*

fun FlowContent.pressureCard(pressure: Int) {
    div(classes = "card bg-base-100 shadow col-span-3") {
        div(classes = "card-body") {
            h2(classes = "card-title") { +"Speicherflasche" }
            pressureWidget(pressure)
        }
    }
}

fun FlowContent.pressureWidget(pressure: Int) {
    val textColor = when {
        pressure < 100 -> "text-error"
        pressure < 200 -> "text-warning"
        else -> "text-success"
    }
    val bgColor = when {
        pressure < 100 -> "bg-error"
        pressure < 200 -> "bg-warning"
        else -> "bg-success"
    }
    val percentage = ((pressure.coerceIn(0, 300).toFloat() / 300f) * 100).toInt()

    div {
        id = "pressure-widget"
        div(classes = "text-center mb-4") {
            span(classes = "text-4xl font-bold $textColor") { +"$pressure bar" }
        }

        input(type = InputType.range, classes = "range range-xs range-primary w-full") {
            id = "pressure-slider"
            min = "0"
            max = "300"
            step = "5"
            value = "$pressure"
            name = "pressure"
            attributes["hx-post"] = "/filling-station/pressure"
            attributes["hx-target"] = "#pressure-widget"
            attributes["hx-swap"] = "outerHTML"
            attributes["hx-trigger"] = "change"
            attributes["hx-include"] = "#pressure-slider"
        }

        div(classes = "flex justify-between text-sm text-base-content/60 mt-1") {
            span { +"0 bar" }
            span { +"300 bar" }
        }

        div(classes = "w-full bg-base-300 rounded-full h-3 mt-3") {
            div(classes = "h-3 rounded-full $bgColor") {
                style = "width: $percentage%"
            }
        }
    }
}

package de.tscbremen.dergeraet.fillingstation.infra.adapter.input.web.components

import de.tscbremen.dergeraet.fillingstation.domain.FillingStationTankSection
import kotlinx.html.*

fun FlowContent.tankSectionCard(section: FillingStationTankSection, count: Int) {
    val sectionId = section.name.lowercase()
    div(classes = "card bg-base-100 shadow") {
        div(classes = "card-body items-center text-center") {
            h2(classes = "card-title") { +section.label() }
            tankCounter(section, count)
        }
    }
}

fun FlowContent.tankCounter(section: FillingStationTankSection, count: Int) {
    val sectionId = section.name.lowercase()
    div(classes = "flex items-center gap-4 mt-2") {
        id = "counter-$sectionId"
        button(classes = "btn btn-circle btn-outline border-border btn-lg") {
            attributes["hx-post"] = "/filling-station/$sectionId/decrement"
            attributes["hx-target"] = "#counter-$sectionId"
            attributes["hx-swap"] = "outerHTML"
            iconMinus()
        }
        span(classes = "text-4xl font-bold w-16 text-center") {
            +"$count"
        }
        button(classes = "btn btn-circle btn-outline border-border btn-lg") {
            attributes["hx-post"] = "/filling-station/$sectionId/increment"
            attributes["hx-target"] = "#counter-$sectionId"
            attributes["hx-swap"] = "outerHTML"
            iconPlus()
        }
    }
}

object IconSvgs {
    fun plus(classes: String = "size-6") = """
        <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="$classes">
          <path stroke-linecap="round" stroke-linejoin="round" d="M12 4.5v15m7.5-7.5h-15" />
        </svg>
    """.trimIndent()

    fun minus(classes: String = "size-6") = """
        <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor" class="$classes">
          <path stroke-linecap="round" stroke-linejoin="round" d="M5 12h14" />
        </svg>
    """.trimIndent()
}

fun HTMLTag.iconPlus(classes: String = "w-6 h-6") {
    unsafe {
        +IconSvgs.plus(classes)
    }
}

fun HTMLTag.iconMinus(classes: String = "w-6 h-6") {
    unsafe {
        +IconSvgs.minus(classes)
    }
}
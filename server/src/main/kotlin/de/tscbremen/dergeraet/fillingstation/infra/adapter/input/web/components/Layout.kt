package de.tscbremen.dergeraet.fillingstation.infra.adapter.input.web.components

import kotlinx.html.*

fun HTML.dashboardPage(content: BODY.() -> Unit) {
    head {
        meta(charset = "UTF-8")
        meta(name = "viewport", content = "width=device-width, initial-scale=1.0")
        title("TSC Bremen - Gerätestatus")
        link(rel = "stylesheet", href = "/static/css/output.css")
        script(src = "https://unpkg.com/htmx.org@2.0.4") {}
    }
    body(classes = "bg-base-200 min-h-screen") {
        section(classes = "px-4 sticky top-0 mt-0 mb-0 bg-white border-b z-50 border-[#F5F5F5] md:px-0") {
            div(classes = "flex relative mx-auto max-w-6xl items-center justify-items-center") {
                div(classes = "min-h-1 flex relative") {
                    div(classes = "flex p-2 pl-0 justify-items-center items-center md:p-4") {
                        div(classes = "mb-0") {
                            div(classes = "-mt-[15px] -mb-[25px] max-md:mt-0 max-md:mb-0") {
                                a(href = "https://www.tsc-bremen.de/") {
                                    img(
                                        src = "/static/images/logo.png",
                                        alt = "TSC Bremen",
                                        classes = "border-[10px] border-white rounded-full w-[80px] h-[80px] md:w-[114px] md:h-[114px]"
                                    )
                                }
                            }
                        }
                        div(classes = "flex flex-col text-[#f09c00]") {
                            style = "font-size: 1.3rem; line-height: 1.5em; letter-spacing: 1px;"
                            span { +"Tauchsportclub" }
                            span(classes = "font-semibold") { +"BREMEN E.V" }
                        }
                    }
                }
            }
        }
        div(classes = "max-w-4xl mx-auto p-4") {
            this@body.content()
        }
    }
}

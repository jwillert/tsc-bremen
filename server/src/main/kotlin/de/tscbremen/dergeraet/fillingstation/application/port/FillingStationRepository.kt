package de.tscbremen.dergeraet.fillingstation.application.port

import de.tscbremen.dergeraet.fillingstation.domain.FillingStation

interface FillingStationRepository {
    fun find(): FillingStation
    fun save(station: FillingStation)
}

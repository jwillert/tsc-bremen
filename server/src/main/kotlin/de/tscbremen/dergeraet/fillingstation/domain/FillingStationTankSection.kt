package de.tscbremen.dergeraet.fillingstation.domain

enum class FillingStationTankSection {
    FOYER, COMPRESSOR_ROOM, COMPRESSOR;

    fun label(): String = when (this) {
        FOYER -> "Vorraum"
        COMPRESSOR_ROOM -> "Kompressorraum"
        COMPRESSOR -> "Kompressor"
    }
}

fun String.toFillingStationTankSection(): FillingStationTankSection =
    FillingStationTankSection.valueOf(this.uppercase())

package de.tscbremen.dergeraet.fillingstation.domain

private const val ROOM_MAX_COUNT = 10
private const val COMPRESSOR_MAX_COUNT = 10

class FillingStation(
    val id: FillingStationId,
    foyerTankCount: TankCount,
    compressorRoomTankCount: TankCount,
    compressorTankCount: TankCount,
    storageTankPressure: TankPressure,
) {
    companion object {
        const val DEFAULT_ID = "default"

        fun createNew(): FillingStation =
            FillingStation(
                FillingStationId(DEFAULT_ID),
                TankCount(0),
                TankCount(0),
                TankCount(0),
                TankPressure(0),
            )
    }

    var foyerTankCount: TankCount = foyerTankCount
        private set
    var compressorRoomTankCount: TankCount = compressorRoomTankCount
        private set
    var compressorTankCount: TankCount = compressorTankCount
        private set
    var storageTankPressure: TankPressure = storageTankPressure
        private set

    fun updatePressure(newPressure: TankPressure) {
        this.storageTankPressure = newPressure
    }

    fun incrementTank(section: FillingStationTankSection) {
        when (section) {
            FillingStationTankSection.FOYER -> foyerTankCount = increment(foyerTankCount, ROOM_MAX_COUNT, section)
            FillingStationTankSection.COMPRESSOR_ROOM -> compressorRoomTankCount = increment(compressorRoomTankCount, ROOM_MAX_COUNT, section)
            FillingStationTankSection.COMPRESSOR -> compressorTankCount = increment(compressorTankCount, COMPRESSOR_MAX_COUNT, section)
        }
    }

    fun decrementTank(section: FillingStationTankSection) {
        when (section) {
            FillingStationTankSection.FOYER -> foyerTankCount = decrement(foyerTankCount, section)
            FillingStationTankSection.COMPRESSOR_ROOM -> compressorRoomTankCount = decrement(compressorRoomTankCount, section)
            FillingStationTankSection.COMPRESSOR -> compressorTankCount = decrement(compressorTankCount, section)
        }
    }

    fun countForSection(section: FillingStationTankSection): TankCount = when (section) {
        FillingStationTankSection.FOYER -> foyerTankCount
        FillingStationTankSection.COMPRESSOR_ROOM -> compressorRoomTankCount
        FillingStationTankSection.COMPRESSOR -> compressorTankCount
    }

    private fun increment(current: TankCount, max: Int, section: FillingStationTankSection): TankCount {
        val next = current.value + 1
        if (next > max) error("Capacity exceeded for $section: max is $max")
        return TankCount(next)
    }

    private fun decrement(current: TankCount, section: FillingStationTankSection): TankCount {
        val next = current.value - 1
        if (next < 0) error("Cannot decrement below 0 for $section")
        return TankCount(next)
    }
}

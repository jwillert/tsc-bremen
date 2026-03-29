package de.tscbremen.dergeraet.fillingstation.infra.adapter.output.persistence

import org.jetbrains.exposed.v1.core.Table

object FillingStationTable : Table("filling_station") {
    val id = varchar("id", 36)
    val foyerTankCount = integer("foyer_tank_count").default(0)
    val compressorRoomTankCount = integer("compressor_room_tank_count").default(0)
    val compressorTankCount = integer("compressor_tank_count").default(0)
    val storageTankPressure = integer("storage_tank_pressure").default(0)

    override val primaryKey = PrimaryKey(id)
}

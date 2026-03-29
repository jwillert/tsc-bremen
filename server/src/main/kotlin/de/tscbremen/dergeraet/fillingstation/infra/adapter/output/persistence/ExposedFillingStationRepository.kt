package de.tscbremen.dergeraet.fillingstation.infra.adapter.output.persistence

import de.tscbremen.dergeraet.fillingstation.application.port.FillingStationRepository
import de.tscbremen.dergeraet.fillingstation.domain.*
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.upsert

class ExposedFillingStationRepository : FillingStationRepository {

    override fun find(): FillingStation {
        val row = FillingStationTable.selectAll()
            .where { FillingStationTable.id eq FillingStation.DEFAULT_ID }
            .singleOrNull()

        return if (row == null) {
            val new = FillingStation.createNew()
            save(new)
            new
        } else {
            FillingStation(
                id = FillingStationId(row[FillingStationTable.id]),
                foyerTankCount = TankCount(row[FillingStationTable.foyerTankCount]),
                compressorRoomTankCount = TankCount(row[FillingStationTable.compressorRoomTankCount]),
                compressorTankCount = TankCount(row[FillingStationTable.compressorTankCount]),
                storageTankPressure = TankPressure(row[FillingStationTable.storageTankPressure]),
            )
        }
    }

    override fun save(station: FillingStation) {
        FillingStationTable.upsert {
            it[id] = station.id.value
            it[foyerTankCount] = station.foyerTankCount.value
            it[compressorRoomTankCount] = station.compressorRoomTankCount.value
            it[compressorTankCount] = station.compressorTankCount.value
            it[storageTankPressure] = station.storageTankPressure.value
        }
    }
}

package de.tscbremen.dergeraet.fillingstation.application.service

import de.tscbremen.dergeraet.fillingstation.application.port.FillingStationRepository
import de.tscbremen.dergeraet.fillingstation.domain.FillingStation
import de.tscbremen.dergeraet.fillingstation.domain.FillingStationTankSection
import de.tscbremen.dergeraet.fillingstation.domain.TankPressure
import dev.jwillert.ddd.UnitOfWork

class FillingStationService(
    private val repository: FillingStationRepository,
    private val uow: UnitOfWork,
) {
    suspend fun getFillingStation(): FillingStation = uow {
        repository.find()
    }

    suspend fun increment(section: FillingStationTankSection): FillingStation = uow {
        val station = repository.find()
        station.incrementTank(section)
        repository.save(station)
        station
    }

    suspend fun decrement(section: FillingStationTankSection): FillingStation = uow {
        val station = repository.find()
        station.decrementTank(section)
        repository.save(station)
        station
    }

    suspend fun updatePressure(pressure: Int): FillingStation = uow {
        val station = repository.find()
        station.updatePressure(TankPressure(pressure))
        repository.save(station)
        station
    }
}

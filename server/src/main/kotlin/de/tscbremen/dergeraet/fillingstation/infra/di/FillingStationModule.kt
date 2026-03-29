package de.tscbremen.dergeraet.fillingstation.infra.di

import de.tscbremen.dergeraet.fillingstation.application.port.FillingStationRepository
import de.tscbremen.dergeraet.fillingstation.application.service.FillingStationService
import de.tscbremen.dergeraet.fillingstation.infra.adapter.output.persistence.ExposedFillingStationRepository
import dev.jwillert.ddd.UnitOfWork
import dev.jwillert.ddd.exposed.ExposedUnitOfWork
import org.koin.dsl.module

val fillingStationModule = module {
    single<UnitOfWork> { ExposedUnitOfWork() }
    single<FillingStationRepository> { ExposedFillingStationRepository() }
    single { FillingStationService(get(), get()) }
}

package ru.example.planetcatalog.domain.usecase

import ru.example.planetcatalog.domain.model.PlanetFilter
import ru.example.planetcatalog.domain.repository.PlanetFilterRepository

class SavePlanetFilterUseCase(
    private val repository: PlanetFilterRepository
) {
    suspend operator fun invoke(filter: PlanetFilter) = repository.saveFilter(filter)
}

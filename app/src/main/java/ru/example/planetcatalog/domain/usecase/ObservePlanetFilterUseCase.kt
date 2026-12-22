package ru.example.planetcatalog.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.example.planetcatalog.domain.model.PlanetFilter
import ru.example.planetcatalog.domain.repository.PlanetFilterRepository

class ObservePlanetFilterUseCase(
    private val repository: PlanetFilterRepository
) {
    operator fun invoke(): Flow<PlanetFilter> = repository.filter
}

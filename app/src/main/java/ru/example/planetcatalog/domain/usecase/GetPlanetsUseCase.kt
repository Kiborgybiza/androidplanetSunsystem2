package ru.example.planetcatalog.domain.usecase

import ru.example.planetcatalog.domain.model.Planet
import ru.example.planetcatalog.domain.repository.PlanetRepository

class GetPlanetsUseCase(
    private val repository: PlanetRepository
) {
    suspend operator fun invoke(): List<Planet> = repository.getPlanets()
}

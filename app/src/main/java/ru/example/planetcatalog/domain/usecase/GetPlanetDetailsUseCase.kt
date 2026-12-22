package ru.example.planetcatalog.domain.usecase

import ru.example.planetcatalog.domain.model.Planet
import ru.example.planetcatalog.domain.repository.PlanetRepository

class GetPlanetDetailsUseCase(
    private val repository: PlanetRepository
) {
    suspend operator fun invoke(id: Int, epoch: String): Planet =
        repository.getPlanetDetails(id, epoch)
}

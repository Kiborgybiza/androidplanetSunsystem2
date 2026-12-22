package ru.example.planetcatalog.domain.usecase

import ru.example.planetcatalog.domain.model.Planet
import ru.example.planetcatalog.domain.repository.FavoritesRepository

/** Добавляет планету в Room либо удаляет её, если она уже была избранной. */
class ToggleFavoriteUseCase(
    private val repository: FavoritesRepository
) {
    suspend operator fun invoke(planet: Planet) {
        if (repository.isFavorite(planet.id)) {
            repository.removeFavorite(planet.id)
        } else {
            repository.addFavorite(planet)
        }
    }
}

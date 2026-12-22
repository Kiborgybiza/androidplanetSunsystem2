package ru.example.planetcatalog.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.example.planetcatalog.domain.model.Planet
import ru.example.planetcatalog.domain.repository.FavoritesRepository

class ObserveFavoritesUseCase(
    private val repository: FavoritesRepository
) {
    operator fun invoke(): Flow<List<Planet>> = repository.observeFavorites()
}

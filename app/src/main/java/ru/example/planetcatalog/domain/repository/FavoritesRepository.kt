package ru.example.planetcatalog.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.example.planetcatalog.domain.model.Planet

/** Доменный контракт локального хранения избранного. */
interface FavoritesRepository {
    fun observeFavorites(): Flow<List<Planet>>
    suspend fun isFavorite(planetId: Int): Boolean
    suspend fun addFavorite(planet: Planet)
    suspend fun removeFavorite(planetId: Int)
}

package ru.example.planetcatalog.data.local

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import ru.example.planetcatalog.domain.model.Planet
import ru.example.planetcatalog.domain.repository.FavoritesRepository

class FavoritesRepositoryImpl(
    private val dao: FavoritePlanetDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : FavoritesRepository {

    override fun observeFavorites(): Flow<List<Planet>> =
        dao.observeAll().map { entities -> entities.map { entity -> entity.toDomain() } }

    override suspend fun isFavorite(planetId: Int): Boolean = withContext(ioDispatcher) {
        dao.isFavorite(planetId)
    }

    override suspend fun addFavorite(planet: Planet) = withContext(ioDispatcher) {
        dao.upsert(planet.toFavoriteEntity())
    }

    override suspend fun removeFavorite(planetId: Int) = withContext(ioDispatcher) {
        dao.deleteById(planetId)
    }
}

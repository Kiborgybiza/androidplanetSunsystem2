package ru.example.planetcatalog.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.example.planetcatalog.domain.model.PlanetFilter

/** Доменный контракт хранения фильтров, не зависящий от DataStore. */
interface PlanetFilterRepository {
    val filter: Flow<PlanetFilter>
    suspend fun saveFilter(filter: PlanetFilter)
}

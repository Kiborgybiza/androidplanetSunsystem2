package ru.example.planetcatalog.domain.repository

import ru.example.planetcatalog.domain.model.Planet

interface PlanetRepository {
    suspend fun getPlanets(): List<Planet>
    suspend fun getPlanetDetails(id: Int, epoch: String): Planet
}

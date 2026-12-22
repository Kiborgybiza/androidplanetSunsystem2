package ru.example.planetcatalog.data.network

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Url

interface SolarSystemApi {

    @GET("gh/Lazzaro83/Solar-System@{version}/planets.json")
    suspend fun getPlanetsFromCdn(
        // master, tag или commit подставляются непосредственно в путь запроса.
        @Path("version") version: String
    ): List<PlanetDto>

    @GET
    suspend fun getPlanetsFromGitHub(
        // Абсолютный URL резервного хоста формирует репозиторий.
        @Url url: String
    ): List<PlanetDto>
}

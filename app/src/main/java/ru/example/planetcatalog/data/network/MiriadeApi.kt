package ru.example.planetcatalog.data.network

import retrofit2.http.GET
import retrofit2.http.Query

interface MiriadeApi {

    @GET("ephemph.php?-get=models&-name=p%3A&-mime=json&-from=SolarSystemCatalog")
    suspend fun getPlanetModels(): List<PlanetModelDto>

    @GET("ephemph.php")
    suspend fun getPhysicalEphemeris(
        @Query("-name") name: String,
        @Query("-ep") epoch: String,
        @Query("-nbd") numberOfDates: Int = 1,
        @Query("-observer") observer: String = "500",
        @Query("-so") modelId: Int? = null,
        @Query("-mime") mime: String = "json",
        @Query("-from") from: String = "SolarSystemCatalog"
    ): MiriadeEphemerisResponse
}

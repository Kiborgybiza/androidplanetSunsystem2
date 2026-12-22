package ru.example.planetcatalog.data.repository

import android.util.Log
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.example.planetcatalog.data.network.MiriadeApi
import ru.example.planetcatalog.data.network.PlanetDto
import ru.example.planetcatalog.data.network.PlanetModelDto
import ru.example.planetcatalog.data.network.PlanetNames
import ru.example.planetcatalog.data.network.SolarSystemApi
import ru.example.planetcatalog.data.network.toDomain
import ru.example.planetcatalog.domain.model.Planet
import ru.example.planetcatalog.domain.repository.PlanetRepository

class PlanetRepositoryImpl(
    private val miriadeApi: MiriadeApi,
    private val solarSystemApi: SolarSystemApi,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : PlanetRepository {

    private val defaultModelIds = mapOf(
        1 to 1, 2 to 1, 3 to 1, 4 to 1,
        5 to 1, 6 to 3, 7 to 3, 8 to 2
    )

    private var listCache: List<Planet>? = null
    private val detailsCache = mutableMapOf<Pair<Int, String>, Planet>()

    override suspend fun getPlanets(): List<Planet> = withContext(ioDispatcher) {
        listCache ?: try {
            loadMiriadePlanets()
        } catch (exception: IOException) {
            Log.w("PlanetRepository", "Miriade недоступен, загружаем резервный JSON", exception)
            loadGitHubPlanets()
        }.also { listCache = it }
    }

    override suspend fun getPlanetDetails(id: Int, epoch: String): Planet =
        withContext(ioDispatcher) {
            val key = id to epoch
            detailsCache[key] ?: run {
                val summary = listCache?.firstOrNull { it.id == id }
                try {
                    val response = miriadeApi.getPhysicalEphemeris(
                        name = "p:${PlanetNames.english(id)}",
                        epoch = epoch,
                        // Землю нельзя наблюдать из её собственного центра.
                        observer = if (id == 3) "@sun" else "500",
                        // Для части планет модель id=1 отсутствует, поэтому задаём допустимый id.
                        modelId = summary?.modelId ?: defaultModelIds[id]
                    )
                    if (response.flag != null && response.flag != 1) {
                        throw IOException(response.message ?: "Ошибка Miriade")
                    }
                    val data = response.data.firstOrNull()
                        ?: throw IOException("Miriade не вернул эфемериды")

                    Planet(
                        id = id,
                        name = PlanetNames.english(id),
                        nameRu = PlanetNames.russian(id),
                        source = "IMCCE Miriade",
                        rotationRateDegPerDay = summary?.rotationRateDegPerDay,
                        modelId = summary?.modelId,
                        physicalModel = response.sso?.parameters?.physicalModel,
                        diameterKm = response.sso?.parameters?.diameter,
                        epoch = data.date,
                        observerDistanceAu = data.observerDistanceAu,
                        // При наблюдении Земли от Солнца Dobs уже является её дистанцией до Солнца.
                        heliocentricDistanceAu = data.heliocentricDistanceAu
                            ?: if (id == 3) data.observerDistanceAu else null,
                        radialVelocityKmPerSecond = data.radialVelocity,
                        visualMagnitude = data.visualMagnitude
                    )
                } catch (exception: IOException) {
                    Log.w("PlanetRepository", "Детали Miriade недоступны, используем GitHub", exception)
                    loadGitHubPlanets().firstOrNull { it.id == id }
                        ?: throw NoSuchElementException("Планета с id $id не найдена")
                }.also { detailsCache[key] = it }
            }
        }

    private suspend fun loadMiriadePlanets(): List<Planet> =
        miriadeApi.getPlanetModels()
            .filter { dto -> dto.ssoNum in 1..8 }
            .groupBy { dto -> dto.ssoNum!! }
            .map { (id, models) ->
                // У одной планеты может быть несколько моделей: берём самую новую.
                val model = models.maxWithOrNull(
                    compareBy<PlanetModelDto> { it.ssoModelDbId.orEmpty() }
                        .thenBy { it.ssoModelId ?: 0 }
                )!!
                Planet(
                    id = id,
                    name = PlanetNames.english(id),
                    nameRu = PlanetNames.russian(id),
                    source = "IMCCE Miriade",
                    rotationRateDegPerDay = model.rotationRate,
                    modelId = model.ssoModelId,
                    physicalModel = "IAU ${model.ssoModelDbId ?: ""} · ${model.ssoModelId ?: 1}"
                )
            }
            .sortedBy { planet -> planet.id }
            .ifEmpty { throw IOException("Miriade вернул пустой список планет") }

    private suspend fun loadGitHubPlanets(): List<Planet> = try {
        solarSystemApi.getPlanetsFromCdn("master").toDomainPlanets()
    } catch (exception: IOException) {
        Log.w("PlanetRepository", "CDN недоступен, пробуем raw.githubusercontent.com", exception)
        solarSystemApi.getPlanetsFromGitHub(
            "https://raw.githubusercontent.com/Lazzaro83/Solar-System/master/planets.json"
        ).toDomainPlanets()
    }

    private fun List<PlanetDto>.toDomainPlanets(): List<Planet> =
        mapNotNull { dto -> dto.toDomain() }
            .sortedBy { planet -> planet.id }
            .ifEmpty { throw IOException("Резервный источник вернул пустой список") }
}

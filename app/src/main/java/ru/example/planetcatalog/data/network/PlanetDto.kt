package ru.example.planetcatalog.data.network

import ru.example.planetcatalog.domain.model.Planet

/** Поля резервного набора Lazzaro83/Solar-System/planets.json. */
data class PlanetDto(
    val position: String? = null,
    val name: String? = null,
    val velocity: String? = null,
    val distance: String? = null,
    val description: String? = null
)

fun PlanetDto.toDomain(): Planet? {
    val planetId = position?.toIntOrNull() ?: return null
    val planetName = name?.trim().orEmpty()
    if (planetId !in 1..8 || planetName.isEmpty()) return null

    return Planet(
        id = planetId,
        name = planetName,
        nameRu = PlanetNames.russian(planetId),
        source = "GitHub / Lazzaro83 Solar-System",
        velocityKmPerSecond = velocity,
        distanceMillionKm = distance,
        description = description
    )
}

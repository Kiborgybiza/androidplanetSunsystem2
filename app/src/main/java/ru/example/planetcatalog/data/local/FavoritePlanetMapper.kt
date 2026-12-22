package ru.example.planetcatalog.data.local

import ru.example.planetcatalog.domain.model.Planet

/** Отдельные функции преобразования не дают Room-зависимостям попасть в domain. */
fun Planet.toFavoriteEntity() = FavoritePlanetEntity(
    id = id,
    name = name,
    nameRu = nameRu,
    source = source,
    rotationRateDegPerDay = rotationRateDegPerDay,
    modelId = modelId,
    physicalModel = physicalModel,
    diameterKm = diameterKm,
    epoch = epoch,
    observerDistanceAu = observerDistanceAu,
    heliocentricDistanceAu = heliocentricDistanceAu,
    radialVelocityKmPerSecond = radialVelocityKmPerSecond,
    visualMagnitude = visualMagnitude,
    velocityKmPerSecond = velocityKmPerSecond,
    distanceMillionKm = distanceMillionKm,
    description = description
)

fun FavoritePlanetEntity.toDomain() = Planet(
    id = id,
    name = name,
    nameRu = nameRu,
    source = source,
    rotationRateDegPerDay = rotationRateDegPerDay,
    modelId = modelId,
    physicalModel = physicalModel,
    diameterKm = diameterKm,
    epoch = epoch,
    observerDistanceAu = observerDistanceAu,
    heliocentricDistanceAu = heliocentricDistanceAu,
    radialVelocityKmPerSecond = radialVelocityKmPerSecond,
    visualMagnitude = visualMagnitude,
    velocityKmPerSecond = velocityKmPerSecond,
    distanceMillionKm = distanceMillionKm,
    description = description
)

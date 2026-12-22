package ru.example.planetcatalog.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Полная локальная копия карточки: для просмотра избранного сеть не нужна. */
@Entity(tableName = "favorite_planets")
data class FavoritePlanetEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val nameRu: String,
    val source: String,
    val rotationRateDegPerDay: Double?,
    val modelId: Int?,
    val physicalModel: String?,
    val diameterKm: Double?,
    val epoch: String?,
    val observerDistanceAu: Double?,
    val heliocentricDistanceAu: Double?,
    val radialVelocityKmPerSecond: Double?,
    val visualMagnitude: Double?,
    val velocityKmPerSecond: String?,
    val distanceMillionKm: String?,
    val description: String?
)

package ru.example.planetcatalog.domain.model

/** Единая доменная модель для Miriade и резервного JSON-набора. */
data class Planet(
    val id: Int,
    val name: String,
    val nameRu: String,
    val source: String,
    val rotationRateDegPerDay: Double? = null,
    val modelId: Int? = null,
    val physicalModel: String? = null,
    val diameterKm: Double? = null,
    val epoch: String? = null,
    val observerDistanceAu: Double? = null,
    val heliocentricDistanceAu: Double? = null,
    val radialVelocityKmPerSecond: Double? = null,
    val visualMagnitude: Double? = null,
    val velocityKmPerSecond: String? = null,
    val distanceMillionKm: String? = null,
    val description: String? = null
)

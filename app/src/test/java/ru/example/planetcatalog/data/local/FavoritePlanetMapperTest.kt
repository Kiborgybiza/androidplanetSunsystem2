package ru.example.planetcatalog.data.local

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.example.planetcatalog.domain.model.Planet

class FavoritePlanetMapperTest {

    @Test
    fun `room copy preserves every physical ephemeris field`() {
        val original = Planet(
            id = 4,
            name = "Mars",
            nameRu = "Марс",
            source = "IMCCE Miriade",
            rotationRateDegPerDay = 350.89,
            modelId = 1,
            physicalModel = "IAU 2024 · 1",
            diameterKm = 6_779.0,
            epoch = "2026-12-22 00:00:00",
            observerDistanceAu = 0.62,
            heliocentricDistanceAu = 1.52,
            radialVelocityKmPerSecond = 12.4,
            visualMagnitude = 1.8,
            velocityKmPerSecond = "24.07",
            distanceMillionKm = "227.9",
            description = "Тестовая локальная запись"
        )

        val restored = original.toFavoriteEntity().toDomain()

        assertEquals(original, restored)
    }
}

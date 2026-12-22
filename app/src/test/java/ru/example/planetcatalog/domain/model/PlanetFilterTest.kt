package ru.example.planetcatalog.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.example.planetcatalog.ui.cache.FilterBadgeCache

class PlanetFilterTest {

    private val mars = Planet(
        id = 4,
        name = "Mars",
        nameRu = "Марс",
        source = "test"
    )
    private val jupiter = Planet(
        id = 5,
        name = "Jupiter",
        nameRu = "Юпитер",
        source = "test"
    )

    @Test
    fun `default filter keeps every planet and hides badge`() {
        val filter = PlanetFilter.DEFAULT
        val badgeCache = FilterBadgeCache()

        badgeCache.update(filter)

        assertTrue(filter.matches(mars))
        assertTrue(filter.matches(jupiter))
        assertFalse(badgeCache.isVisible.value)
    }

    @Test
    fun `name filter supports russian and english names`() {
        assertTrue(PlanetFilter(nameQuery = "мар").matches(mars))
        assertTrue(PlanetFilter(nameQuery = "mars").matches(mars))
        assertFalse(PlanetFilter(nameQuery = "venus").matches(mars))
    }

    @Test
    fun `diameter and group filters work together`() {
        val filter = PlanetFilter(minDiameterKm = 10_000.0, group = PlanetGroup.GIANT)

        assertTrue(filter.matches(jupiter))
        assertFalse(filter.matches(mars))
        assertFalse(filter.isDefault())
    }

    @Test
    fun `non default filter activates shared badge cache`() {
        val badgeCache = FilterBadgeCache()

        badgeCache.update(PlanetFilter(group = PlanetGroup.TERRESTRIAL))

        assertTrue(badgeCache.isVisible.value)
    }
}

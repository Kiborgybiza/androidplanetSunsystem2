package ru.example.planetcatalog.domain.model

/** Три доступные настройки: название, минимальный диаметр и группа планет. */
data class PlanetFilter(
    val nameQuery: String = "",
    val minDiameterKm: Double = 0.0,
    val group: PlanetGroup = PlanetGroup.ALL
) {
    /** Бейдж показывается только если хотя бы одна настройка отличается от стандартной. */
    fun isDefault(): Boolean =
        nameQuery.isBlank() && minDiameterKm <= 0.0 && group == PlanetGroup.ALL

    /** Фильтрация выполняется локально над уже полученным из сети списком. */
    fun matches(planet: Planet): Boolean {
        val queryMatches = nameQuery.isBlank() ||
            planet.name.contains(nameQuery.trim(), ignoreCase = true) ||
            planet.nameRu.contains(nameQuery.trim(), ignoreCase = true)

        // В кратком ответе Miriade нет диаметра, поэтому используем справочные значения.
        val diameter = planet.diameterKm ?: referenceDiametersKm[planet.id] ?: 0.0
        val diameterMatches = diameter >= minDiameterKm
        val groupMatches = when (group) {
            PlanetGroup.ALL -> true
            PlanetGroup.TERRESTRIAL -> planet.id in 1..4
            PlanetGroup.GIANT -> planet.id in 5..8
        }
        return queryMatches && diameterMatches && groupMatches
    }

    companion object {
        val DEFAULT = PlanetFilter()

        private val referenceDiametersKm = mapOf(
            1 to 4_878.8,
            2 to 12_103.6,
            3 to 12_742.0,
            4 to 6_779.0,
            5 to 139_822.0,
            6 to 116_464.0,
            7 to 50_724.0,
            8 to 49_244.0
        )
    }
}

enum class PlanetGroup {
    ALL,
    TERRESTRIAL,
    GIANT
}

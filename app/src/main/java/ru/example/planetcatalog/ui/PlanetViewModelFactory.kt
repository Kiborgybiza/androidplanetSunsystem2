package ru.example.planetcatalog.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ru.example.planetcatalog.domain.usecase.GetPlanetDetailsUseCase
import ru.example.planetcatalog.domain.usecase.GetPlanetsUseCase
import ru.example.planetcatalog.domain.usecase.ObserveFavoritesUseCase
import ru.example.planetcatalog.domain.usecase.ObservePlanetFilterUseCase
import ru.example.planetcatalog.domain.usecase.SavePlanetFilterUseCase
import ru.example.planetcatalog.domain.usecase.ToggleFavoriteUseCase
import ru.example.planetcatalog.ui.cache.FilterBadgeCache

/** Передаёт зависимости в общий ViewModel, не нарушая границы слоёв. */
class PlanetViewModelFactory(
    private val getPlanetsUseCase: GetPlanetsUseCase,
    private val getPlanetDetailsUseCase: GetPlanetDetailsUseCase,
    private val observePlanetFilterUseCase: ObservePlanetFilterUseCase,
    private val savePlanetFilterUseCase: SavePlanetFilterUseCase,
    private val observeFavoritesUseCase: ObserveFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val filterBadgeCache: FilterBadgeCache
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlanetViewModel::class.java)) {
            return PlanetViewModel(
                getPlanetsUseCase = getPlanetsUseCase,
                getPlanetDetailsUseCase = getPlanetDetailsUseCase,
                observePlanetFilterUseCase = observePlanetFilterUseCase,
                savePlanetFilterUseCase = savePlanetFilterUseCase,
                observeFavoritesUseCase = observeFavoritesUseCase,
                toggleFavoriteUseCase = toggleFavoriteUseCase,
                filterBadgeCache = filterBadgeCache
            ) as T
        }
        throw IllegalArgumentException("Неизвестный класс ViewModel: ${modelClass.name}")
    }
}

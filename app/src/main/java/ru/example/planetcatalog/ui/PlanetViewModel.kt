package ru.example.planetcatalog.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonSyntaxException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import ru.example.planetcatalog.domain.model.Planet
import ru.example.planetcatalog.domain.model.PlanetFilter
import ru.example.planetcatalog.domain.model.PlanetGroup
import ru.example.planetcatalog.domain.usecase.GetPlanetDetailsUseCase
import ru.example.planetcatalog.domain.usecase.GetPlanetsUseCase
import ru.example.planetcatalog.domain.usecase.ObserveFavoritesUseCase
import ru.example.planetcatalog.domain.usecase.ObservePlanetFilterUseCase
import ru.example.planetcatalog.domain.usecase.SavePlanetFilterUseCase
import ru.example.planetcatalog.domain.usecase.ToggleFavoriteUseCase
import ru.example.planetcatalog.ui.cache.FilterBadgeCache

data class CatalogUiState(
    val planets: List<Planet> = emptyList(),
    val filter: PlanetFilter = PlanetFilter.DEFAULT,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class DetailsUiState(
    val planet: Planet? = null,
    val planetId: Int? = null,
    val epochInput: String = "now",
    val appliedEpoch: String = "now",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class FiltersUiState(
    val nameQuery: String = "",
    val minDiameterInput: String = "",
    val group: PlanetGroup = PlanetGroup.ALL,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val closeScreen: Boolean = false
)

data class FavoritesUiState(
    val planets: List<Planet> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class PlanetViewModel(
    private val getPlanetsUseCase: GetPlanetsUseCase,
    private val getPlanetDetailsUseCase: GetPlanetDetailsUseCase,
    private val observePlanetFilterUseCase: ObservePlanetFilterUseCase,
    private val savePlanetFilterUseCase: SavePlanetFilterUseCase,
    private val observeFavoritesUseCase: ObserveFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val filterBadgeCache: FilterBadgeCache
) : ViewModel() {

    private val _catalogState = MutableStateFlow(CatalogUiState())
    val catalogState: StateFlow<CatalogUiState> = _catalogState.asStateFlow()

    private val _detailsState = MutableStateFlow(DetailsUiState())
    val detailsState: StateFlow<DetailsUiState> = _detailsState.asStateFlow()

    private val _filtersState = MutableStateFlow(FiltersUiState())
    val filtersState: StateFlow<FiltersUiState> = _filtersState.asStateFlow()

    private val _favoritesState = MutableStateFlow(FavoritesUiState())
    val favoritesState: StateFlow<FavoritesUiState> = _favoritesState.asStateFlow()

    // Состояние бейджа живёт только в общем оперативном кэше.
    val filterBadgeVisible: StateFlow<Boolean> = filterBadgeCache.isVisible

    private var allPlanets: List<Planet> = emptyList()
    private var listJob: Job? = null
    private var detailsJob: Job? = null

    init {
        observeSavedFilter()
        observeFavorites()
        loadPlanets()
    }

    /** Восстанавливает фильтр после нового запуска и сразу применяет его к списку. */
    private fun observeSavedFilter() {
        viewModelScope.launch {
            observePlanetFilterUseCase().collect { filter ->
                filterBadgeCache.update(filter)
                _catalogState.update { state ->
                    state.copy(
                        filter = filter,
                        planets = allPlanets.filter { planet -> filter.matches(planet) }
                    )
                }
                _filtersState.update { state ->
                    if (state.isSaving) state else state.copy(
                        nameQuery = filter.nameQuery,
                        minDiameterInput = filter.minDiameterKm.toInputString(),
                        group = filter.group
                    )
                }
            }
        }
    }

    /** Room работает локально, поэтому подписка продолжает выдавать данные без сети. */
    private fun observeFavorites() {
        viewModelScope.launch {
            observeFavoritesUseCase().collect { planets ->
                _favoritesState.update {
                    it.copy(planets = planets, isLoading = false, errorMessage = null)
                }
            }
        }
    }

    fun loadPlanets() {
        listJob?.cancel()
        listJob = viewModelScope.launch {
            _catalogState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                allPlanets = getPlanetsUseCase()
                _catalogState.update { state ->
                    state.copy(
                        planets = allPlanets.filter { planet -> state.filter.matches(planet) },
                        isLoading = false
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("PlanetViewModel", "Ошибка загрузки списка", exception)
                _catalogState.update {
                    it.copy(isLoading = false, errorMessage = exception.toUserMessage())
                }
            }
        }
    }

    fun onFilterNameChange(value: String) {
        _filtersState.update {
            it.copy(nameQuery = value.take(60), errorMessage = null, closeScreen = false)
        }
    }

    fun onMinDiameterChange(value: String) {
        _filtersState.update {
            it.copy(minDiameterInput = value.take(20), errorMessage = null, closeScreen = false)
        }
    }

    fun onPlanetGroupChange(group: PlanetGroup) {
        _filtersState.update { it.copy(group = group, errorMessage = null, closeScreen = false) }
    }

    fun resetFiltersEditor() {
        _filtersState.update {
            FiltersUiState(nameQuery = "", minDiameterInput = "", group = PlanetGroup.ALL)
        }
    }

    /** Сохраняет три значения в DataStore, обновляет бейдж и перезагружает видимый список. */
    fun applyFilters() {
        val editor = _filtersState.value
        val minimum = editor.minDiameterInput.trim().replace(',', '.')
            .ifEmpty { "0" }
            .toDoubleOrNull()
        if (minimum == null || minimum < 0.0) {
            _filtersState.update {
                it.copy(errorMessage = "Введите неотрицательный диаметр в километрах")
            }
            return
        }

        val filter = PlanetFilter(
            nameQuery = editor.nameQuery.trim(),
            minDiameterKm = minimum,
            group = editor.group
        )
        viewModelScope.launch {
            _filtersState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                savePlanetFilterUseCase(filter)
                filterBadgeCache.update(filter)
                loadPlanets()
                _filtersState.update { it.copy(isSaving = false, closeScreen = true) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("PlanetViewModel", "Ошибка сохранения фильтров", exception)
                _filtersState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "Не удалось сохранить настройки. Попробуйте ещё раз."
                    )
                }
            }
        }
    }

    fun onFiltersScreenClosed() {
        _filtersState.update { it.copy(closeScreen = false) }
    }

    fun toggleFavorite(planet: Planet) {
        viewModelScope.launch {
            try {
                toggleFavoriteUseCase(planet)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("PlanetViewModel", "Ошибка изменения избранного", exception)
                _favoritesState.update {
                    it.copy(errorMessage = "Не удалось изменить избранное. Попробуйте ещё раз.")
                }
            }
        }
    }

    fun onEpochInputChange(value: String) {
        _detailsState.update { it.copy(epochInput = value.take(40), errorMessage = null) }
    }

    fun applyEpoch() {
        val state = _detailsState.value
        val id = state.planetId ?: return
        if (state.epochInput.isBlank()) {
            _detailsState.update { it.copy(errorMessage = "Введите now, ISO-дату или Julian date") }
            return
        }
        loadPlanetDetails(id, state.epochInput.trim())
    }

    fun loadPlanetDetails(id: Int, epoch: String = _detailsState.value.appliedEpoch) {
        detailsJob?.cancel()
        detailsJob = viewModelScope.launch {
            _detailsState.update {
                DetailsUiState(
                    planetId = id,
                    epochInput = epoch,
                    appliedEpoch = epoch,
                    isLoading = true
                )
            }
            try {
                val planet = getPlanetDetailsUseCase(id, epoch)
                _detailsState.update {
                    it.copy(planet = planet, isLoading = false, errorMessage = null)
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("PlanetViewModel", "Ошибка загрузки деталей", exception)
                _detailsState.update {
                    it.copy(isLoading = false, errorMessage = exception.toUserMessage())
                }
            }
        }
    }

    private fun Double.toInputString(): String = when {
        this <= 0.0 -> ""
        this % 1.0 == 0.0 -> toLong().toString()
        else -> toString()
    }

    private fun Throwable.toUserMessage(): String = when (this) {
        is UnknownHostException ->
            "DNS не смог найти сервер. Проверьте интернет, DNS или смените сеть."
        is SocketTimeoutException ->
            "Сервер отвечает слишком долго. Попробуйте ещё раз."
        is ConnectException ->
            "Не удалось подключиться к Miriade и резервным источникам. Проверьте сеть."
        is SSLHandshakeException ->
            "Ошибка SSL. Проверьте дату и время телефона. Причина: " +
                (message ?: "не указана")
        is HttpException ->
            "Сервер вернул HTTP ${code()}: ${message()}."
        is JsonSyntaxException ->
            "Сервер вернул неожиданный формат данных: ${message ?: "ошибка JSON"}"
        is NoSuchElementException ->
            message ?: "Запрошенная планета не найдена."
        is IOException ->
            "Ошибка сети (${this::class.java.simpleName}): ${message ?: "без описания"}"
        else ->
            "${this::class.java.simpleName}: ${message ?: "Неизвестная ошибка"}"
    }
}

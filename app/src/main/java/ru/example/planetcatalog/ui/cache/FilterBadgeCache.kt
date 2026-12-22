package ru.example.planetcatalog.ui.cache

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.example.planetcatalog.domain.model.PlanetFilter

/**
 * Общий оперативный кэш для каталога и экрана настроек.
 * Создаётся через DI и ничего не записывает в DataStore или Room.
 */
class FilterBadgeCache {
    private val _isVisible = MutableStateFlow(false)
    val isVisible: StateFlow<Boolean> = _isVisible.asStateFlow()

    fun update(filter: PlanetFilter) {
        _isVisible.value = !filter.isDefault()
    }
}

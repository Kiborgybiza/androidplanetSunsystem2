package ru.example.planetcatalog.data.settings

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import ru.example.planetcatalog.domain.model.PlanetFilter
import ru.example.planetcatalog.domain.model.PlanetGroup
import ru.example.planetcatalog.domain.repository.PlanetFilterRepository

/** Единственный Preferences DataStore приложения для настроек фильтрации. */
private val Context.filterDataStore by preferencesDataStore(name = "planet_filters")

class PlanetFilterRepositoryImpl(
    private val context: Context
) : PlanetFilterRepository {

    override val filter: Flow<PlanetFilter> = context.filterDataStore.data
        .catch { exception ->
            // При повреждении чтения возвращаем настройки по умолчанию, остальные ошибки не скрываем.
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences ->
            PlanetFilter(
                nameQuery = preferences[Keys.NAME_QUERY].orEmpty(),
                minDiameterKm = preferences[Keys.MIN_DIAMETER] ?: 0.0,
                group = preferences[Keys.GROUP]
                    ?.let { name -> runCatching { PlanetGroup.valueOf(name) }.getOrNull() }
                    ?: PlanetGroup.ALL
            )
        }

    override suspend fun saveFilter(filter: PlanetFilter) {
        // edit атомарно записывает все три настройки и сохраняет их после выгрузки приложения.
        context.filterDataStore.edit { preferences ->
            preferences[Keys.NAME_QUERY] = filter.nameQuery.trim()
            preferences[Keys.MIN_DIAMETER] = filter.minDiameterKm
            preferences[Keys.GROUP] = filter.group.name
        }
    }

    private object Keys {
        val NAME_QUERY = stringPreferencesKey("name_query")
        val MIN_DIAMETER = doublePreferencesKey("min_diameter_km")
        val GROUP = stringPreferencesKey("planet_group")
    }
}

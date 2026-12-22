package ru.example.planetcatalog.di

import android.content.Context
import androidx.room.Room
import ru.example.planetcatalog.data.local.AppDatabase
import ru.example.planetcatalog.data.local.FavoritesRepositoryImpl
import ru.example.planetcatalog.data.local.ProfileImageRepositoryImpl
import ru.example.planetcatalog.data.network.ResumeRepositoryImpl
import ru.example.planetcatalog.data.reminder.ClassReminderSchedulerImpl
import ru.example.planetcatalog.data.repository.PlanetRepositoryImpl
import ru.example.planetcatalog.data.settings.PlanetFilterRepositoryImpl
import ru.example.planetcatalog.data.settings.ProfileRepositoryImpl
import ru.example.planetcatalog.domain.usecase.GetPlanetDetailsUseCase
import ru.example.planetcatalog.domain.usecase.GetPlanetsUseCase
import ru.example.planetcatalog.domain.usecase.ObserveFavoritesUseCase
import ru.example.planetcatalog.domain.usecase.ObservePlanetFilterUseCase
import ru.example.planetcatalog.domain.usecase.SavePlanetFilterUseCase
import ru.example.planetcatalog.domain.usecase.ToggleFavoriteUseCase
import ru.example.planetcatalog.ui.cache.FilterBadgeCache

/** Ручной DI-контейнер: каждый общий объект создаётся один раз на процесс. */
class AppContainer(context: Context) {
    private val applicationContext = context.applicationContext

    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "planet_catalog.db"
        ).build()
    }

    private val planetRepository by lazy {
        PlanetRepositoryImpl(
            miriadeApi = NetworkModule.miriadeApi,
            solarSystemApi = NetworkModule.solarSystemApi
        )
    }
    private val filterRepository by lazy { PlanetFilterRepositoryImpl(applicationContext) }
    private val favoritesRepository by lazy {
        FavoritesRepositoryImpl(database.favoritePlanetDao())
    }

    val getPlanetsUseCase by lazy { GetPlanetsUseCase(planetRepository) }
    val getPlanetDetailsUseCase by lazy { GetPlanetDetailsUseCase(planetRepository) }
    val observePlanetFilterUseCase by lazy { ObservePlanetFilterUseCase(filterRepository) }
    val savePlanetFilterUseCase by lazy { SavePlanetFilterUseCase(filterRepository) }
    val observeFavoritesUseCase by lazy { ObserveFavoritesUseCase(favoritesRepository) }
    val toggleFavoriteUseCase by lazy { ToggleFavoriteUseCase(favoritesRepository) }

    // Зависимости профиля имеют разную ответственность: данные, изображения и документы.
    val profileRepository by lazy { ProfileRepositoryImpl(applicationContext) }
    val profileImageRepository by lazy { ProfileImageRepositoryImpl(applicationContext) }
    val resumeRepository by lazy { ResumeRepositoryImpl(applicationContext) }
    val reminderScheduler by lazy { ClassReminderSchedulerImpl(applicationContext) }

    // Один экземпляр кэша передаётся общему ViewModel каталога и настроек.
    val filterBadgeCache by lazy { FilterBadgeCache() }
}

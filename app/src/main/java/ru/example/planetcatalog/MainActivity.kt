package ru.example.planetcatalog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import ru.example.planetcatalog.di.AppContainer
import ru.example.planetcatalog.ui.PlanetCatalogApp
import ru.example.planetcatalog.ui.PlanetViewModel
import ru.example.planetcatalog.ui.PlanetViewModelFactory
import ru.example.planetcatalog.ui.profile.ProfileViewModel
import ru.example.planetcatalog.ui.profile.ProfileViewModelFactory
import ru.example.planetcatalog.ui.theme.PlanetCatalogTheme

class MainActivity : ComponentActivity() {

    private val container by lazy { AppContainer(applicationContext) }
    private val planetViewModel: PlanetViewModel by viewModels {
        PlanetViewModelFactory(
            getPlanetsUseCase = container.getPlanetsUseCase,
            getPlanetDetailsUseCase = container.getPlanetDetailsUseCase,
            observePlanetFilterUseCase = container.observePlanetFilterUseCase,
            savePlanetFilterUseCase = container.savePlanetFilterUseCase,
            observeFavoritesUseCase = container.observeFavoritesUseCase,
            toggleFavoriteUseCase = container.toggleFavoriteUseCase,
            filterBadgeCache = container.filterBadgeCache
        )
    }
    private val profileViewModel: ProfileViewModel by viewModels {
        ProfileViewModelFactory(
            profileRepository = container.profileRepository,
            imageRepository = container.profileImageRepository,
            resumeRepository = container.resumeRepository,
            reminderScheduler = container.reminderScheduler
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PlanetCatalogTheme {
                PlanetCatalogApp(
                    viewModel = planetViewModel,
                    profileViewModel = profileViewModel
                )
            }
        }
    }
}

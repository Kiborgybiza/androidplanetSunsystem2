package ru.example.planetcatalog.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.example.planetcatalog.ui.profile.ProfileViewModel
import ru.example.planetcatalog.ui.screens.CatalogScreen
import ru.example.planetcatalog.ui.screens.EditProfileScreen
import ru.example.planetcatalog.ui.screens.FavoritesScreen
import ru.example.planetcatalog.ui.screens.FiltersScreen
import ru.example.planetcatalog.ui.screens.PlanetDetailsScreen
import ru.example.planetcatalog.ui.screens.ProfileScreen

object Routes {
    const val CATALOG = "catalog"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
    const val FILTERS = "filters"
    const val EDIT_PROFILE = "editProfile"
    const val PLANET_ID = "planetId"
    const val DETAILS = "details/{$PLANET_ID}"
    const val FAVORITE_DETAILS = "favoriteDetails/{$PLANET_ID}"

    fun details(planetId: Int) = "details/$planetId"
    fun favoriteDetails(planetId: Int) = "favoriteDetails/$planetId"
}

enum class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Catalog(Routes.CATALOG, "Каталог", Icons.Outlined.Home),
    Favorites(Routes.FAVORITES, "Избранное", Icons.Outlined.FavoriteBorder),
    Profile(Routes.PROFILE, "Профиль", Icons.Outlined.Person)
}

@Composable
fun PlanetCatalogApp(
    viewModel: PlanetViewModel,
    profileViewModel: ProfileViewModel
) {
    val navController = rememberNavController()
    val catalogState by viewModel.catalogState.collectAsStateWithLifecycle()
    val detailsState by viewModel.detailsState.collectAsStateWithLifecycle()
    val filtersState by viewModel.filtersState.collectAsStateWithLifecycle()
    val favoritesState by viewModel.favoritesState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.state.collectAsStateWithLifecycle()
    val showFilterBadge by viewModel.filterBadgeVisible.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = BottomDestination.entries.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    BottomDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(destination.icon, contentDescription = destination.label)
                            },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        }
    ) { outerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.CATALOG,
            modifier = Modifier.padding(outerPadding)
        ) {
            composable(Routes.CATALOG) {
                CatalogScreen(
                    state = catalogState,
                    showFilterBadge = showFilterBadge,
                    onRetry = viewModel::loadPlanets,
                    onFiltersClick = { navController.navigate(Routes.FILTERS) },
                    onPlanetClick = { planetId ->
                        navController.navigate(Routes.details(planetId))
                    }
                )
            }

            composable(Routes.FILTERS) {
                FiltersScreen(
                    state = filtersState,
                    onNameChange = viewModel::onFilterNameChange,
                    onMinDiameterChange = viewModel::onMinDiameterChange,
                    onGroupChange = viewModel::onPlanetGroupChange,
                    onReset = viewModel::resetFiltersEditor,
                    onApply = viewModel::applyFilters,
                    onBackClick = { navController.popBackStack() },
                    onCloseHandled = viewModel::onFiltersScreenClosed
                )
            }

            composable(Routes.FAVORITES) {
                FavoritesScreen(
                    state = favoritesState,
                    onPlanetClick = { planetId ->
                        navController.navigate(Routes.favoriteDetails(planetId))
                    },
                    onRemoveClick = viewModel::toggleFavorite
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    state = profileState,
                    onEditClick = {
                        profileViewModel.openEditor()
                        navController.navigate(Routes.EDIT_PROFILE)
                    },
                    onDownloadResume = profileViewModel::downloadResume,
                    onResumeOpenHandled = profileViewModel::onResumeOpenHandled
                )
            }

            composable(Routes.EDIT_PROFILE) {
                val closeEditor: () -> Unit = {
                    profileViewModel.cancelEditing()
                    navController.popBackStack()
                    Unit
                }
                EditProfileScreen(
                    state = profileState,
                    onFullNameChange = profileViewModel::onFullNameChange,
                    onPositionChange = profileViewModel::onPositionChange,
                    onResumeUrlChange = profileViewModel::onResumeUrlChange,
                    onFavoriteClassTimeChange = profileViewModel::onFavoriteClassTimeChange,
                    onGalleryAvatar = profileViewModel::importGalleryAvatar,
                    onPrepareCamera = profileViewModel::prepareCameraPhoto,
                    onCameraResult = profileViewModel::onCameraResult,
                    onCameraLaunchFailed = profileViewModel::onCameraLaunchFailed,
                    onCameraPermissionDenied = profileViewModel::onCameraPermissionDenied,
                    onNotificationPermissionDenied = profileViewModel::onNotificationPermissionDenied,
                    onSave = profileViewModel::saveProfile,
                    onClose = closeEditor,
                    onCloseHandled = profileViewModel::onEditorCloseHandled
                )
            }

            composable(
                route = Routes.DETAILS,
                arguments = listOf(
                    navArgument(Routes.PLANET_ID) { type = NavType.IntType }
                )
            ) { entry ->
                val planetId = entry.arguments?.getInt(Routes.PLANET_ID) ?: -1
                LaunchedEffect(planetId) {
                    viewModel.loadPlanetDetails(planetId, "now")
                }

                val currentPlanet = detailsState.planet
                PlanetDetailsScreen(
                    state = detailsState,
                    onEpochInputChange = viewModel::onEpochInputChange,
                    onApplyEpoch = viewModel::applyEpoch,
                    isFavorite = currentPlanet != null && favoritesState.planets.any {
                        it.id == currentPlanet.id
                    },
                    onFavoriteClick = {
                        currentPlanet?.let(viewModel::toggleFavorite)
                    },
                    onBackClick = { navController.popBackStack() },
                    onRetry = { viewModel.loadPlanetDetails(planetId) }
                )
            }

            composable(
                route = Routes.FAVORITE_DETAILS,
                arguments = listOf(
                    navArgument(Routes.PLANET_ID) { type = NavType.IntType }
                )
            ) { entry ->
                val planetId = entry.arguments?.getInt(Routes.PLANET_ID) ?: -1
                val savedPlanet = favoritesState.planets.firstOrNull { it.id == planetId }

                // Если планету удалили с этой страницы, возвращаемся к списку избранного.
                LaunchedEffect(planetId, favoritesState.isLoading, savedPlanet) {
                    if (!favoritesState.isLoading && savedPlanet == null) {
                        navController.popBackStack()
                    }
                }

                // Состояние собирается только из Room: сетевой UseCase здесь не вызывается.
                val localDetailsState = DetailsUiState(
                    planet = savedPlanet,
                    planetId = planetId,
                    epochInput = savedPlanet?.epoch ?: "now",
                    appliedEpoch = savedPlanet?.epoch ?: "now",
                    isLoading = favoritesState.isLoading
                )
                PlanetDetailsScreen(
                    state = localDetailsState,
                    onEpochInputChange = {},
                    onApplyEpoch = {},
                    isFavorite = savedPlanet != null,
                    onFavoriteClick = {
                        savedPlanet?.let(viewModel::toggleFavorite)
                    },
                    isOffline = true,
                    onBackClick = { navController.popBackStack() },
                    onRetry = {}
                )
            }
        }
    }
}

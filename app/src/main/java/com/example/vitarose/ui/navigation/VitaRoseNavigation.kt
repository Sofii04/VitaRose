package com.example.vitarose.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.vitarose.ui.detail.DetailScreen
import com.example.vitarose.ui.detail.DetailErrorScreen
import com.example.vitarose.ui.detail.DetailLoadingScreen
import com.example.vitarose.ui.favorites.FavoritesScreen
import com.example.vitarose.ui.home.HomeScreen
import com.example.vitarose.ui.model.MockRecipes
import com.example.vitarose.ui.settings.SettingsScreen
import com.example.vitarose.data.preferences.UserPreferences
import com.example.vitarose.ui.settings.SettingsViewModel
import com.example.vitarose.ui.favorites.FavoritesViewModel
import com.example.vitarose.ui.home.HomeViewModel
import com.example.vitarose.ui.home.MealDetailUiState

object Routes {
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val DETAIL = "detail/{recipeId}"
    fun detail(recipeId: String) = "detail/$recipeId"
}

private data class BottomDestination(val route: String, val label: String, val symbol: String)

private val bottomDestinations = listOf(
    BottomDestination(Routes.HOME, "Inicio", "⌂"),
    BottomDestination(Routes.FAVORITES, "Favoritos", "♥"),
    BottomDestination(Routes.SETTINGS, "Ajustes", "⚙")
)

/** Centraliza el grafo y mantiene Detail fuera de la navegación inferior. */
@Composable
fun VitaRoseApp(
    preferences: UserPreferences,
    settingsViewModel: SettingsViewModel,
    favoritesViewModel: FavoritesViewModel,
    homeViewModel: HomeViewModel,
    navController: NavHostController = rememberNavController()
) {
    val allFavorites by favoritesViewModel.allFavorites.collectAsState()
    val filteredFavorites by favoritesViewModel.favorites.collectAsState()
    val selectedFilter by favoritesViewModel.selectedFilter.collectAsState()
    val mealState by homeViewModel.mealState.collectAsState()
    val mealDetailState by homeViewModel.detailState.collectAsState()
    val selectedMealCategory by homeViewModel.selectedCategory.collectAsState()
    val favoriteIds = allFavorites.mapTo(mutableSetOf()) { it.id }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomDestinations.any { it.route == currentRoute }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    bottomDestinations.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Text(destination.symbol) },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController, startDestination = Routes.HOME, modifier = Modifier.padding(innerPadding)) {
            composable(Routes.HOME) {
                val initialSection = if (preferences.rememberLastSection) {
                    preferences.lastSection
                } else {
                    preferences.defaultSection
                }
                HomeScreen(
                    initialSection = initialSection,
                    mealState = mealState,
                    selectedMealCategory = selectedMealCategory,
                    favoriteIds = favoriteIds,
                    onMealSearch = homeViewModel::searchMeals,
                    onMealCategorySelected = homeViewModel::selectCategory,
                    onRetryMeals = homeViewModel::retry,
                    onSectionSelected = settingsViewModel::selectHomeSection,
                    onFavoriteClick = favoritesViewModel::toggle,
                    onRecipeClick = { navController.navigate(Routes.detail(it)) }
                )
            }
            composable(Routes.FAVORITES) {
                FavoritesScreen(
                    favorites = filteredFavorites,
                    selectedFilter = selectedFilter,
                    onFilterChange = favoritesViewModel::setFilter,
                    onRemoveFavorite = favoritesViewModel::remove,
                    onRecipeClick = { navController.navigate(Routes.detail(it)) }
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    preferences = preferences,
                    onDarkModeChange = settingsViewModel::setDarkMode,
                    onDefaultSectionChange = settingsViewModel::setDefaultSection,
                    onRememberLastSectionChange = settingsViewModel::setRememberLastSection
                )
            }
            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { entry ->
                val recipeId = entry.arguments?.getString("recipeId")
                val isRemoteMeal = recipeId?.all(Char::isDigit) == true
                if (isRemoteMeal) {
                    LaunchedEffect(recipeId) { homeViewModel.loadMealDetail(recipeId) }
                    when (val state = mealDetailState) {
                        MealDetailUiState.Idle, MealDetailUiState.Loading ->
                            DetailLoadingScreen(onBack = navController::popBackStack)
                        is MealDetailUiState.Error -> DetailErrorScreen(
                            message = state.message,
                            onBack = navController::popBackStack,
                            onRetry = { homeViewModel.loadMealDetail(recipeId) }
                        )
                        is MealDetailUiState.Success -> {
                            val recipe = state.meal.copy(isFavorite = recipeId in favoriteIds)
                            DetailScreen(
                                recipe = recipe,
                                onBack = navController::popBackStack,
                                onFavoriteClick = { favoritesViewModel.toggle(recipe) }
                            )
                        }
                    }
                } else {
                    val sourceRecipe = MockRecipes.firstOrNull { it.id == recipeId }
                        ?: allFavorites.firstOrNull { it.id == recipeId }
                    val recipe = sourceRecipe?.copy(isFavorite = recipeId in favoriteIds)
                    if (recipe != null) {
                        DetailScreen(
                            recipe = recipe,
                            onBack = navController::popBackStack,
                            onFavoriteClick = { favoritesViewModel.toggle(recipe) }
                        )
                    }
                }
            }
        }
    }
}

package com.example.vitarose.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.vitarose.ui.favorites.FavoritesScreen
import com.example.vitarose.ui.home.HomeScreen
import com.example.vitarose.ui.model.MockRecipes
import com.example.vitarose.ui.settings.SettingsScreen
import com.example.vitarose.data.preferences.UserPreferences
import com.example.vitarose.ui.settings.SettingsViewModel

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
    navController: NavHostController = rememberNavController()
) {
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
                    onSectionSelected = settingsViewModel::selectHomeSection,
                    onRecipeClick = { navController.navigate(Routes.detail(it)) }
                )
            }
            composable(Routes.FAVORITES) { FavoritesScreen { navController.navigate(Routes.detail(it)) } }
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
                val recipe = MockRecipes.firstOrNull { it.id == entry.arguments?.getString("recipeId") }
                if (recipe != null) DetailScreen(recipe = recipe, onBack = navController::popBackStack)
            }
        }
    }
}

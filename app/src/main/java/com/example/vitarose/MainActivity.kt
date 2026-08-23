package com.example.vitarose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.vitarose.data.preferences.VitaRosePreferences
import com.example.vitarose.data.repository.PreferencesRepository
import com.example.vitarose.data.local.VitaRoseDatabase
import com.example.vitarose.data.repository.FavoritesRepository
import com.example.vitarose.ui.favorites.FavoritesViewModel
import com.example.vitarose.ui.navigation.VitaRoseApp
import com.example.vitarose.ui.settings.SettingsViewModel
import com.example.vitarose.ui.theme.VitaRoseTheme
import com.example.vitarose.data.remote.RetrofitProvider
import com.example.vitarose.data.repository.MealRepository
import com.example.vitarose.ui.home.HomeViewModel
import com.example.vitarose.data.repository.CocktailRepository

class MainActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels {
        SettingsViewModel.Factory(
            PreferencesRepository(VitaRosePreferences(applicationContext))
        )
    }
    private val favoritesViewModel: FavoritesViewModel by viewModels {
        FavoritesViewModel.Factory(
            FavoritesRepository(VitaRoseDatabase.getInstance(applicationContext))
        )
    }
    private val homeViewModel: HomeViewModel by viewModels {
        HomeViewModel.Factory(
            MealRepository(RetrofitProvider.mealApiService),
            CocktailRepository(RetrofitProvider.cocktailApiService)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // StateFlow recompone la raíz cuando DataStore emite una preferencia nueva.
            val preferences by settingsViewModel.preferences.collectAsState()
            VitaRoseTheme(darkTheme = preferences.darkMode) {
                VitaRoseApp(
                    preferences = preferences,
                    settingsViewModel = settingsViewModel,
                    favoritesViewModel = favoritesViewModel,
                    homeViewModel = homeViewModel
                )
            }
        }
    }
}

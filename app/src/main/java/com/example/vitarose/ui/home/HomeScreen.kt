package com.example.vitarose.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.vitarose.data.preferences.ContentSection
import com.example.vitarose.ui.components.CategoryChip
import com.example.vitarose.ui.components.RecipeCard
import com.example.vitarose.ui.components.VitaRoseSearchBar
import com.example.vitarose.ui.components.VitaRoseTopBar
import com.example.vitarose.ui.model.RecipeType
import com.example.vitarose.ui.model.RecipeUiModel

private val mealCategories = listOf("Breakfast", "Chicken", "Seafood", "Vegetarian", "Dessert")
private val cocktailCategories = listOf("Ordinary Drink", "Cocktail", "Shake", "Other / Unknown", "Coffee / Tea")

/** Presenta comidas y cócteles remotos manteniendo separados sus filtros y búsquedas. */
@Composable
fun HomeScreen(
    initialSection: ContentSection,
    mealState: MealUiState,
    selectedMealCategory: String,
    cocktailState: CocktailUiState,
    selectedCocktailCategory: String,
    favoriteKeys: Set<String>,
    onMealSearch: (String) -> Unit,
    onMealCategorySelected: (String) -> Unit,
    onRetryMeals: () -> Unit,
    onCocktailSearch: (String) -> Unit,
    onCocktailCategorySelected: (String) -> Unit,
    onRetryCocktails: () -> Unit,
    onSectionSelected: (ContentSection) -> Unit,
    onFavoriteClick: (RecipeUiModel) -> Unit,
    onRecipeClick: (RecipeType, String) -> Unit
) {
    var mealQuery by rememberSaveable { mutableStateOf("") }
    var cocktailQuery by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable(initialSection) {
        mutableStateOf(if (initialSection == ContentSection.COCKTAILS) RecipeType.COCKTAIL else RecipeType.FOOD)
    }
    Column(modifier = Modifier.fillMaxSize()) {
        VitaRoseTopBar("VitaRosé", "Sabores delicados para momentos especiales")
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                VitaRoseSearchBar(
                    query = if (selectedType == RecipeType.FOOD) mealQuery else cocktailQuery,
                    onQueryChange = { value ->
                        if (selectedType == RecipeType.FOOD) mealQuery = value else cocktailQuery = value
                    },
                    onSearch = {
                        if (selectedType == RecipeType.FOOD) onMealSearch(mealQuery)
                        else onCocktailSearch(cocktailQuery)
                    }
                )
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryChip("Comidas", selectedType == RecipeType.FOOD) {
                        selectedType = RecipeType.FOOD
                        onSectionSelected(ContentSection.MEALS)
                    }
                    CategoryChip("Cócteles", selectedType == RecipeType.COCKTAIL) {
                        selectedType = RecipeType.COCKTAIL
                        onSectionSelected(ContentSection.COCKTAILS)
                    }
                }
            }
            if (selectedType == RecipeType.FOOD) {
                item { Text("Categorías", style = MaterialTheme.typography.titleLarge) }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(mealCategories) { category ->
                            CategoryChip(category, selectedMealCategory == category) {
                                mealQuery = ""
                                onMealCategorySelected(category)
                            }
                        }
                    }
                }
                item { Text("Recetas para ti", style = MaterialTheme.typography.titleLarge) }
                when (mealState) {
                    MealUiState.Loading -> item {
                        Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    is MealUiState.Error -> item {
                        Column(
                            Modifier.fillMaxWidth().padding(vertical = 30.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(mealState.message, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(onClick = onRetryMeals) { Text("Reintentar") }
                        }
                    }
                    is MealUiState.Success -> items(mealState.meals, key = { it.id }) { meal ->
                        val displayed = meal.copy(isFavorite = "${meal.type.name}:${meal.id}" in favoriteKeys)
                        RecipeCard(
                            recipe = displayed,
                            onClick = { onRecipeClick(RecipeType.FOOD, meal.id) },
                            onFavoriteClick = { onFavoriteClick(displayed) }
                        )
                    }
                }
            } else {
                item { Text("Categorías", style = MaterialTheme.typography.titleLarge) }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(cocktailCategories) { category ->
                            CategoryChip(category, selectedCocktailCategory == category) {
                                cocktailQuery = ""
                                onCocktailCategorySelected(category)
                            }
                        }
                    }
                }
                item { Text("Cócteles para ti", style = MaterialTheme.typography.titleLarge) }
                when (cocktailState) {
                    CocktailUiState.Loading -> item {
                        Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    is CocktailUiState.Error -> item {
                        Column(
                            Modifier.fillMaxWidth().padding(vertical = 30.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(cocktailState.message, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(onClick = onRetryCocktails) { Text("Reintentar") }
                        }
                    }
                    is CocktailUiState.Success -> items(cocktailState.cocktails, key = { it.id }) { cocktail ->
                        val displayed = cocktail.copy(isFavorite = "${cocktail.type.name}:${cocktail.id}" in favoriteKeys)
                        RecipeCard(
                            recipe = displayed,
                            onClick = { onRecipeClick(RecipeType.COCKTAIL, cocktail.id) },
                            onFavoriteClick = { onFavoriteClick(displayed) }
                        )
                    }
                }
            }
        }
    }
}

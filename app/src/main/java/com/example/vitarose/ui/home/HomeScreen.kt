package com.example.vitarose.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.vitarose.ui.components.CategoryChip
import com.example.vitarose.ui.components.RecipeCard
import com.example.vitarose.ui.components.VitaRoseSearchBar
import com.example.vitarose.ui.components.VitaRoseTopBar
import com.example.vitarose.ui.model.MockRecipes
import com.example.vitarose.ui.model.RecipeType
import com.example.vitarose.ui.model.RecipeUiModel
import com.example.vitarose.data.preferences.ContentSection

/** Pantalla principal que filtra datos mock mediante estado local preservable. */
@Composable
fun HomeScreen(
    initialSection: ContentSection,
    favoriteIds: Set<String>,
    onSectionSelected: (ContentSection) -> Unit,
    onFavoriteClick: (RecipeUiModel) -> Unit,
    onRecipeClick: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    // BOTH inicia en Comidas para conservar el diseño actual de dos tabs.
    var selectedType by rememberSaveable(initialSection) {
        mutableStateOf(if (initialSection == ContentSection.COCKTAILS) RecipeType.COCKTAIL else RecipeType.FOOD)
    }
    var selectedCategory by rememberSaveable { mutableStateOf("Todas") }
    val categories = listOf("Todas", "Saludable", "Desayuno", "Refrescante")
    val recipes = MockRecipes.filter {
        it.type == selectedType &&
            (selectedCategory == "Todas" || it.category == selectedCategory) &&
            it.name.contains(query, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        VitaRoseTopBar("VitaRosé", "Sabores delicados para momentos especiales")
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { VitaRoseSearchBar(query, onQueryChange = { query = it }) }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryChip("Comidas", selectedType == RecipeType.FOOD) {
                        selectedType = RecipeType.FOOD
                        selectedCategory = "Todas"
                        onSectionSelected(ContentSection.MEALS)
                    }
                    CategoryChip("Cócteles", selectedType == RecipeType.COCKTAIL) {
                        selectedType = RecipeType.COCKTAIL
                        selectedCategory = "Todas"
                        onSectionSelected(ContentSection.COCKTAILS)
                    }
                }
            }
            item { Text("Categorías", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 6.dp)) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { category -> CategoryChip(category, selectedCategory == category) { selectedCategory = category } }
                }
            }
            item { Text("Selección para ti", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp)) }
            items(recipes, key = { it.id }) { recipe ->
                val displayedRecipe = recipe.copy(isFavorite = recipe.id in favoriteIds)
                RecipeCard(
                    recipe = displayedRecipe,
                    onClick = { onRecipeClick(recipe.id) },
                    onFavoriteClick = { onFavoriteClick(displayedRecipe) }
                )
            }
        }
    }
}

package com.example.vitarose.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.vitarose.ui.components.CategoryChip
import com.example.vitarose.ui.components.RecipeCard
import com.example.vitarose.ui.components.VitaRoseTopBar
import com.example.vitarose.ui.model.MockRecipes
import com.example.vitarose.ui.model.RecipeType

@Composable
fun FavoritesScreen(onRecipeClick: (String) -> Unit) {
    var filter by rememberSaveable { mutableStateOf("Todos") }
    val favorites = MockRecipes.filter { recipe ->
        recipe.isFavorite && when (filter) {
            "Comidas" -> recipe.type == RecipeType.FOOD
            "Cócteles" -> recipe.type == RecipeType.COCKTAIL
            else -> true
        }
    }

    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { VitaRoseTopBar("Mis favoritos", "Tus sabores guardados") }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Todos", "Comidas", "Cócteles").forEach { option -> CategoryChip(option, filter == option) { filter = option } }
            }
        }
        items(favorites, key = { it.id }) { recipe ->
            RecipeCard(recipe, onClick = { onRecipeClick(recipe.id) }, modifier = Modifier.fillMaxWidth())
        }
    }
}

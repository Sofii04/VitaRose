package com.example.vitarose.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.vitarose.ui.components.CategoryChip
import com.example.vitarose.ui.components.RecipeCard
import com.example.vitarose.ui.components.VitaRoseTopBar
import com.example.vitarose.ui.model.RecipeUiModel

/** Renderiza exclusivamente favoritos emitidos por Room; no consulta datos mock. */
@Composable
fun FavoritesScreen(
    favorites: List<RecipeUiModel>,
    selectedFilter: FavoritesFilter,
    onFilterChange: (FavoritesFilter) -> Unit,
    onRemoveFavorite: (RecipeUiModel) -> Unit,
    onRecipeClick: (com.example.vitarose.ui.model.RecipeType, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { VitaRoseTopBar("Mis favoritos", "Tus sabores guardados") }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FavoritesFilter.entries.forEach { filter ->
                    CategoryChip(filter.label, selectedFilter == filter) { onFilterChange(filter) }
                }
            }
        }
        if (favorites.isEmpty()) {
            item {
                Box(Modifier.fillParentMaxHeight(0.65f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("♡", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
                        Text("Aún no tienes favoritos", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                        Text(
                            "Explora recetas y guarda las que quieras preparar después.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(favorites, key = { it.id }) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    onClick = { onRecipeClick(recipe.type, recipe.id) },
                    onFavoriteClick = { onRemoveFavorite(recipe) }
                )
            }
        }
    }
}

private val FavoritesFilter.label: String
    get() = when (this) {
        FavoritesFilter.ALL -> "Todos"
        FavoritesFilter.MEALS -> "Comidas"
        FavoritesFilter.COCKTAILS -> "Cócteles"
    }

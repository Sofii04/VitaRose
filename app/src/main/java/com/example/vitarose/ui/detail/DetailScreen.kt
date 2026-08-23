package com.example.vitarose.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.vitarose.ui.components.VitaRoseTopBar
import com.example.vitarose.ui.model.RecipeUiModel
import com.example.vitarose.ui.theme.ButtonShape

@Composable
fun DetailLoadingScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        VitaRoseTopBar("Detalle", onBack = onBack)
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun DetailErrorScreen(message: String, onBack: () -> Unit, onRetry: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        VitaRoseTopBar("Detalle", onBack = onBack)
        Column(
            Modifier.fillMaxSize().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onRetry, modifier = Modifier.padding(top = 16.dp)) { Text("Reintentar") }
        }
    }
}

/** Detalle temporal desacoplado de red y persistencia; recibe el modelo resuelto por navegación. */
@Composable
fun DetailScreen(
    recipe: RecipeUiModel,
    onBack: () -> Unit,
    onFavoriteClick: () -> Unit,
    onTakePhoto: () -> Unit = {}
) {
    Column(Modifier.fillMaxSize()) {
        VitaRoseTopBar(recipe.name, onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            item {
                Box(
                    Modifier.fillMaxWidth().height(220.dp).background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.large),
                    contentAlignment = Alignment.Center
                ) { Text(recipe.name.take(1), style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary) }
            }
            item {
                Text(recipe.name, style = MaterialTheme.typography.headlineMedium)
                Text("${recipe.category} · ${recipe.type.label}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item { Text("Ingredientes", style = MaterialTheme.typography.titleLarge) }
            items(recipe.ingredients) { ingredient -> Text("• $ingredient", style = MaterialTheme.typography.bodyLarge) }
            item { Text("Preparación", style = MaterialTheme.typography.titleLarge) }
            item { Text(recipe.instructions, style = MaterialTheme.typography.bodyLarge) }
            item {
                OutlinedButton(onClick = onFavoriteClick, modifier = Modifier.fillMaxWidth(), shape = ButtonShape) {
                    Text(if (recipe.isFavorite) "♥ En favoritos" else "♡ Agregar a favoritos")
                }
            }
            item {
                Button(onClick = onTakePhoto, modifier = Modifier.fillMaxWidth(), shape = ButtonShape) {
                    Text("Fotografiar mi preparación")
                }
            }
        }
    }
}

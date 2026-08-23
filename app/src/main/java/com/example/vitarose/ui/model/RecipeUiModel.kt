package com.example.vitarose.ui.model

enum class RecipeType(val label: String) {
    FOOD("Comida"),
    COCKTAIL("Cóctel")
}

/** Modelo de presentación común para datos remotos y favoritos persistidos. */
data class RecipeUiModel(
    val id: String,
    val name: String,
    val category: String,
    val type: RecipeType,
    val image: String? = null,
    val ingredients: List<String>,
    val instructions: String,
    val isFavorite: Boolean = false
)

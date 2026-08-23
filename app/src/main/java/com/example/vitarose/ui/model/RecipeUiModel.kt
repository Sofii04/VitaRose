package com.example.vitarose.ui.model

enum class RecipeType(val label: String) {
    FOOD("Comida"),
    COCKTAIL("Cóctel")
}

/** Modelo exclusivo de presentación para comidas y cócteles durante la fase mock. */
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

val MockRecipes = listOf(
    RecipeUiModel("salmon-bowl", "Salmon Avocado Bowl", "Saludable", RecipeType.FOOD, ingredients = listOf("Salmón", "Aguacate", "Arroz", "Sésamo"), instructions = "Cocina el salmón, sirve sobre el arroz y termina con aguacate y sésamo.", isFavorite = true),
    RecipeUiModel("berry-pancakes", "Berry Pancakes", "Desayuno", RecipeType.FOOD, ingredients = listOf("Harina", "Leche", "Frutos rojos", "Miel"), instructions = "Prepara la mezcla, cocina los pancakes y sirve con frutos rojos."),
    RecipeUiModel("mediterranean-salad", "Mediterranean Salad", "Ensaladas", RecipeType.FOOD, ingredients = listOf("Tomate", "Pepino", "Queso feta", "Aceitunas"), instructions = "Corta los vegetales, mezcla y añade queso feta y aceite de oliva.", isFavorite = true),
    RecipeUiModel("pasta-primavera", "Pasta Primavera", "Pastas", RecipeType.FOOD, ingredients = listOf("Pasta", "Calabacín", "Tomate", "Albahaca"), instructions = "Cocina la pasta y mézclala con los vegetales salteados."),
    RecipeUiModel("strawberry-mojito", "Strawberry Mojito", "Refrescante", RecipeType.COCKTAIL, ingredients = listOf("Fresas", "Hierbabuena", "Lima", "Soda"), instructions = "Macera las fresas con lima, añade hielo, hierbabuena y soda.", isFavorite = true),
    RecipeUiModel("pink-lemon-spritz", "Pink Lemon Spritz", "Spritz", RecipeType.COCKTAIL, ingredients = listOf("Limón rosado", "Agua con gas", "Hielo", "Romero"), instructions = "Combina los ingredientes en una copa con hielo y decora con romero."),
    RecipeUiModel("citrus-martini", "Citrus Martini", "Clásicos", RecipeType.COCKTAIL, ingredients = listOf("Naranja", "Limón", "Vermut", "Hielo"), instructions = "Agita con hielo, cuela y sirve en una copa fría."),
    RecipeUiModel("berry-mocktail", "Berry Mocktail", "Sin alcohol", RecipeType.COCKTAIL, ingredients = listOf("Moras", "Arándanos", "Soda", "Menta"), instructions = "Machaca suavemente las frutas y completa con hielo y soda.", isFavorite = true)
)

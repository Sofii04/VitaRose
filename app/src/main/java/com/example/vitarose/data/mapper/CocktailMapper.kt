package com.example.vitarose.data.mapper

import com.example.vitarose.data.remote.cocktail.CocktailDto
import com.example.vitarose.ui.model.RecipeType
import com.example.vitarose.ui.model.RecipeUiModel

/** Une las 15 posiciones de ingrediente/medida y omite los valores vacíos. */
fun CocktailDto.toUiModel(): RecipeUiModel? {
    val drinkId = idDrink?.takeIf(String::isNotBlank) ?: return null
    val drinkName = strDrink?.takeIf(String::isNotBlank) ?: return null
    val ingredientValues = listOf(
        strIngredient1, strIngredient2, strIngredient3, strIngredient4, strIngredient5,
        strIngredient6, strIngredient7, strIngredient8, strIngredient9, strIngredient10,
        strIngredient11, strIngredient12, strIngredient13, strIngredient14, strIngredient15
    )
    val measureValues = listOf(
        strMeasure1, strMeasure2, strMeasure3, strMeasure4, strMeasure5,
        strMeasure6, strMeasure7, strMeasure8, strMeasure9, strMeasure10,
        strMeasure11, strMeasure12, strMeasure13, strMeasure14, strMeasure15
    )
    val ingredients = ingredientValues.zip(measureValues).mapNotNull { (ingredient, measure) ->
        ingredient?.trim()?.takeIf(String::isNotEmpty)?.let { value ->
            listOfNotNull(measure?.trim()?.takeIf(String::isNotEmpty), value).joinToString(" ")
        }
    }
    return RecipeUiModel(
        id = drinkId,
        name = drinkName,
        category = listOfNotNull(strCategory?.takeIf(String::isNotBlank), strAlcoholic?.takeIf(String::isNotBlank)).joinToString(" · ").ifBlank { "Cóctel" },
        type = RecipeType.COCKTAIL,
        image = strDrinkThumb?.takeIf(String::isNotBlank),
        ingredients = ingredients,
        instructions = strInstructions.orEmpty().trim(),
        isFavorite = false
    )
}

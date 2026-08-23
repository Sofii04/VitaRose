package com.example.vitarose.data.mapper

import com.example.vitarose.data.remote.meal.MealDto
import com.example.vitarose.ui.model.RecipeType
import com.example.vitarose.ui.model.RecipeUiModel

/** Une ingrediente y medida, descartando posiciones nulas o vacías de TheMealDB. */
fun MealDto.toUiModel(): RecipeUiModel? {
    val mealId = idMeal?.takeIf(String::isNotBlank) ?: return null
    val mealName = strMeal?.takeIf(String::isNotBlank) ?: return null
    val ingredientValues = listOf(
        strIngredient1, strIngredient2, strIngredient3, strIngredient4, strIngredient5,
        strIngredient6, strIngredient7, strIngredient8, strIngredient9, strIngredient10,
        strIngredient11, strIngredient12, strIngredient13, strIngredient14, strIngredient15,
        strIngredient16, strIngredient17, strIngredient18, strIngredient19, strIngredient20
    )
    val measureValues = listOf(
        strMeasure1, strMeasure2, strMeasure3, strMeasure4, strMeasure5,
        strMeasure6, strMeasure7, strMeasure8, strMeasure9, strMeasure10,
        strMeasure11, strMeasure12, strMeasure13, strMeasure14, strMeasure15,
        strMeasure16, strMeasure17, strMeasure18, strMeasure19, strMeasure20
    )
    val ingredients = ingredientValues.zip(measureValues).mapNotNull { (ingredient, measure) ->
        ingredient?.trim()?.takeIf(String::isNotEmpty)?.let { value ->
            listOfNotNull(measure?.trim()?.takeIf(String::isNotEmpty), value).joinToString(" ")
        }
    }

    return RecipeUiModel(
        id = mealId,
        name = mealName,
        category = listOfNotNull(strCategory?.takeIf(String::isNotBlank), strArea?.takeIf(String::isNotBlank)).joinToString(" · ").ifBlank { "Comida" },
        type = RecipeType.FOOD,
        image = strMealThumb?.takeIf(String::isNotBlank),
        ingredients = ingredients,
        instructions = strInstructions.orEmpty().trim(),
        isFavorite = false
    )
}

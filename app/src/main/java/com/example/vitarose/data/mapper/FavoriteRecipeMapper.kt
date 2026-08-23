package com.example.vitarose.data.mapper

import com.example.vitarose.data.local.FavoriteRecipeEntity
import com.example.vitarose.ui.model.RecipeType
import com.example.vitarose.ui.model.RecipeUiModel

private const val INGREDIENT_SEPARATOR = "\u001F"

/** Separa el modelo de almacenamiento del modelo que consume Compose. */
fun RecipeUiModel.toFavoriteEntity() = FavoriteRecipeEntity(
    id = id,
    name = name,
    category = category,
    type = type.name,
    imageUrl = image.orEmpty(),
    ingredients = ingredients.joinToString(INGREDIENT_SEPARATOR),
    instructions = instructions
)

fun FavoriteRecipeEntity.toUiModel() = RecipeUiModel(
    id = id,
    name = name,
    category = category,
    type = RecipeType.entries.firstOrNull { it.name == type } ?: RecipeType.FOOD,
    image = imageUrl.ifBlank { null },
    ingredients = ingredients.split(INGREDIENT_SEPARATOR).filter(String::isNotBlank),
    instructions = instructions,
    isFavorite = true
)
